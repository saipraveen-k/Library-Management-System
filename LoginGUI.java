import javax.swing.*;
import java.awt.*;

public class LoginGUI extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginGUI() {

        setTitle("Library Management System");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(30, 39, 46));
        panel.setLayout(null);

        JLabel title = new JLabel("Library Login");
        title.setBounds(140, 20, 200, 30);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        panel.add(title);

        JLabel userLabel = new JLabel("Username");
        userLabel.setBounds(60, 80, 100, 25);
        userLabel.setForeground(Color.WHITE);
        panel.add(userLabel);

        usernameField = new JTextField();   // ✅ use class variable
        usernameField.setBounds(60, 105, 320, 35);
        panel.add(usernameField);

        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(60, 150, 100, 25);
        passLabel.setForeground(Color.WHITE);
        panel.add(passLabel);

        passwordField = new JPasswordField();   // ✅ use class variable
        passwordField.setBounds(60, 175, 320, 35);
        panel.add(passwordField);

        JCheckBox showPass = new JCheckBox("Show Password");
        showPass.setBounds(60, 210, 150, 25);
        showPass.setBackground(new Color(30, 39, 46));
        showPass.setForeground(Color.WHITE);
        panel.add(showPass);

        showPass.addActionListener(e -> {
            if (showPass.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('•');
            }
        });

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(60, 240, 150, 40);
        styleButton(loginBtn);
        panel.add(loginBtn);

        JButton registerBtn = new JButton("Register");
        registerBtn.setBounds(230, 240, 150, 40);
        styleButton(registerBtn);
        panel.add(registerBtn);

        add(panel);

        // LOGIN ACTION
        loginBtn.addActionListener(e -> {

    String username = usernameField.getText().trim();
    String password = new String(passwordField.getPassword()).trim();

    if (username.length() == 0 || password.length() == 0) {
        JOptionPane.showMessageDialog(null, "Fill all details!");
        return;
    }

    String role = LibraryDB.login(username, password);

    if (role == null) {
        JOptionPane.showMessageDialog(null, "Invalid Login!");
    } 
    else if (role.equals("admin")) {
        new AdminGUI();
        dispose();
    } 
    else if (role.equals("user")) {
        new UserGUI(usernameField.getText());
        dispose();
    }
});

        // REGISTER
        registerBtn.addActionListener(e -> {
            new RegisterGUI();
            dispose();
        });

        setVisible(true);
    }

    // Button Styling Method
    private void styleButton(JButton button) {
        button.setFocusPainted(false);
        button.setBackground(new Color(0, 184, 148));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    public static void main(String[] args) {
        new LoginGUI();
    }
}