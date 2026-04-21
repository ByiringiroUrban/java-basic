package com.eevuze.telemedicine.socket;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TelemedicineClient {
    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket("localhost", 9090);
             BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader console = new BufferedReader(new InputStreamReader(System.in))) {

            Thread receiver = new Thread(() -> {
                try {
                    String line;
                    while ((line = serverIn.readLine()) != null) {
                        System.out.println(line);
                    }
                } catch (IOException ignored) {
                }
            });
            receiver.setDaemon(true);
            receiver.start();

            System.out.println("Connected to e-evuze socket server.");
            System.out.println("Commands: LOGIN <username>, SEND <target> <message>, QUIT");

            String input;
            while ((input = console.readLine()) != null) {
                serverOut.println(input);
                if ("QUIT".equalsIgnoreCase(input.trim())) {
                    break;
                }
            }
        }
    }
}
