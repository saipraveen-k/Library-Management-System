import javax.swing.*;
import java.awt.*;

public class RegisterGUI extends JFrame {

    public RegisterGUI() {

        setTitle("User Registration");
        setSize(400, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(44, 62, 80));
        panel.setLayout(null);

        JLabel title = new JLabel("User Account");
        title.setBounds(140, 20, 200, 30);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        panel.add(title);

        // ================= USERNAME =================
        JLabel userLabel = new JLabel("Username");
        userLabel.setBounds(50, 60, 100, 25);
        userLabel.setForeground(Color.WHITE);
        panel.add(userLabel);

        JTextField userField = new JTextField();
        userField.setBounds(50, 80, 300, 35);
        panel.add(userField);

        // ================= EMAIL =================
        JLabel emailLabel = new JLabel("Email");
        emailLabel.setBounds(50, 125, 100, 25);
        emailLabel.setForeground(Color.WHITE);
        panel.add(emailLabel);

        JTextField emailField = new JTextField();
        emailField.setBounds(50, 145, 300, 35);
        panel.add(emailField);

        // ================= PASSWORD =================
        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(50, 190, 100, 25);
        passLabel.setForeground(Color.WHITE);
        panel.add(passLabel);

        JPasswordField passField = new JPasswordField();
        passField.setBounds(50, 210, 300, 35);
        panel.add(passField);

        // Show Password
        JCheckBox showPass = new JCheckBox("Show Password");
        showPass.setBounds(50, 255, 150, 25);
        showPass.setBackground(new Color(44, 62, 80));
        showPass.setForeground(Color.WHITE);
        panel.add(showPass);

        showPass.addActionListener(e -> {
            if (showPass.isSelected()) {
                passField.setEchoChar((char) 0);
            } else {
                passField.setEchoChar('•');
            }
        });

        // ================= BUTTONS =================
        JButton registerBtn = new JButton("Register");
        registerBtn.setBounds(50, 290, 130, 40);
        registerBtn.setBackground(new Color(46, 204, 113));
        registerBtn.setForeground(Color.WHITE);
        panel.add(registerBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(220, 290, 130, 40);
        backBtn.setBackground(new Color(231, 76, 60));
        backBtn.setForeground(Color.WHITE);
        panel.add(backBtn);

        add(panel);

        // Register Logic
        registerBtn.addActionListener(e -> {

            String username = userField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passField.getPassword()).trim();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!");
                return;
            }

            if (!email.contains("@")) {
                JOptionPane.showMessageDialog(this, "Enter valid email!");
                return;
            }

            if (LibraryDB.registerUser(username, password, email)) {
                JOptionPane.showMessageDialog(this, "Registered Successfully!");
                new LoginGUI();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Username Already Exists!");
            }
        });

        backBtn.addActionListener(e -> {
            new LoginGUI();
            dispose();
        });

        setVisible(true);
    }
}