package com.eevuze.telemedicine.socket;

import com.eevuze.telemedicine.dao.DatabaseManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TelemedicineServer {
    private static final int PORT = 9090;
    private final Map<String, PrintWriter> connectedUsers = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        DatabaseManager.initializeSchema();
        new TelemedicineServer().start();
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("e-evuze socket server running on port " + PORT);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            }
        }
    }

    private void handleClient(Socket socket) {
        String username = null;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            out.println("WELCOME. Use: LOGIN <username>");
            String line;
            while ((line = in.readLine()) != null) {
                if (line.startsWith("LOGIN ")) {
                    username = line.substring(6).trim();
                    connectedUsers.put(username, out);
                    out.println("LOGIN_OK");
                } else if (line.startsWith("SEND ")) {
                    // Protocol: SEND <target> <message>
                    String[] parts = line.split(" ", 3);
                    if (parts.length < 3 || username == null) {
                        out.println("ERROR Invalid SEND usage or not logged in.");
                        continue;
                    }
                    relay(username, parts[1], parts[2], out);
                } else if ("QUIT".equalsIgnoreCase(line)) {
                    break;
                } else {
                    out.println("ERROR Unknown command.");
                }
            }
        } catch (IOException e) {
            System.err.println("Client disconnected unexpectedly: " + e.getMessage());
        } finally {
            if (username != null) {
                connectedUsers.remove(username);
            }
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void relay(String from, String to, String message, PrintWriter senderOut) {
        PrintWriter receiverOut = connectedUsers.get(to);
        if (receiverOut == null) {
            senderOut.println("ERROR Target user is offline.");
            return;
        }
        receiverOut.println("MSG " + from + ": " + message);
        senderOut.println("SENT");
    }
}
