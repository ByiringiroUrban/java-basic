package com.eevuze.telemedicine.view;

import com.eevuze.telemedicine.controller.AuthController;
import com.eevuze.telemedicine.model.Role;
import com.eevuze.telemedicine.model.User;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridLayout;
import java.util.Optional;

public class LoginFrame extends JFrame {
    private final AuthController authController = new AuthController();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JComboBox<Role> roleComboBox = new JComboBox<>(new Role[]{Role.DOCTOR, Role.PATIENT});

    public LoginFrame() {
        setTitle("e-evuze Telemedicine - Login");
        setSize(420, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Role:"));
        panel.add(roleComboBox);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> handleLogin());
        panel.add(loginButton);
        add(panel);
    }

    private void handleLogin() {
        Role role = (Role) roleComboBox.getSelectedItem();
        Optional<User> user = authController.login(usernameField.getText(), new String(passwordField.getPassword()), role);

        if (user.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Invalid credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        dispose();
        if (user.get().getRole() == Role.DOCTOR) {
            new DoctorDashboardFrame(user.get()).setVisible(true);
        } else {
            new PatientDashboardFrame(user.get()).setVisible(true);
        }
    }
}
