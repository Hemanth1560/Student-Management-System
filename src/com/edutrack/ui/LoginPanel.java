package com.edutrack.ui;

import com.edutrack.utils.UIUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginPanel extends JPanel {
    private JTextField emailField;
    private JPasswordField passField;
    private JLabel errorLabel;
    private Runnable onLogin;

    public LoginPanel(Runnable onLogin) {
        this.onLogin = onLogin;
        setLayout(new GridBagLayout());
        setBackground(UIUtils.PRIMARY);

        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(UIUtils.WHITE);
        box.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        box.setPreferredSize(new Dimension(420, 480));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 2;

        JPanel logo = new JPanel();
        logo.setPreferredSize(new Dimension(70, 70));
        logo.setBackground(UIUtils.PRIMARY);
        logo.setLayout(new GridBagLayout());
        JLabel icon = new JLabel("\uF19D", SwingConstants.CENTER);
        icon.setFont(new Font("FontAwesome", Font.PLAIN, 32));
        icon.setForeground(UIUtils.WHITE);
        logo.add(icon);
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        box.add(logo, gbc);

        JLabel title = new JLabel("Welcome Back", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        gbc.gridy = 1;
        box.add(title, gbc);

        JLabel sub = new JLabel("Sign in to Student Management System", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(UIUtils.GRAY);
        gbc.gridy = 2;
        gbc.insets = new Insets(4, 0, 24, 0);
        box.add(sub, gbc);

        gbc.insets = new Insets(8, 0, 8, 0);

        JLabel emailLbl = new JLabel("EMAIL ADDRESS");
        emailLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        emailLbl.setForeground(new Color(100, 116, 139));
        gbc.gridy = 3;
        box.add(emailLbl, gbc);

        emailField = new JTextField("admin@edutrack.com");
        UIUtils.styleTextField(emailField);
        gbc.gridy = 4;
        box.add(emailField, gbc);

        JLabel passLbl = new JLabel("PASSWORD");
        passLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        passLbl.setForeground(new Color(100, 116, 139));
        gbc.gridy = 5;
        box.add(passLbl, gbc);

        passField = new JPasswordField("admin123");
        UIUtils.styleTextField(passField);
        gbc.gridy = 6;
        box.add(passField, gbc);

        errorLabel = new JLabel("Invalid credentials", SwingConstants.CENTER);
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        errorLabel.setForeground(UIUtils.DANGER);
        errorLabel.setVisible(false);
        gbc.gridy = 7;
        box.add(errorLabel, gbc);

        JButton loginBtn = new JButton("Sign In");
        UIUtils.styleButton(loginBtn, UIUtils.PRIMARY, UIUtils.WHITE);
        loginBtn.addActionListener(e -> doLogin());
        gbc.gridy = 8;
        gbc.insets = new Insets(16, 0, 8, 0);
        box.add(loginBtn, gbc);

        JLabel demo = new JLabel("<html><center><b>Demo Credentials:</b><br>admin@edutrack.com<br>admin123</center></html>", SwingConstants.CENTER);
        demo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        demo.setForeground(new Color(100, 116, 139));
        demo.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        demo.setOpaque(true);
        demo.setBackground(new Color(248, 250, 252));
        gbc.gridy = 9;
        gbc.insets = new Insets(16, 0, 0, 0);
        box.add(demo, gbc);

        add(box);

        KeyAdapter enterLogin = new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        };
        emailField.addKeyListener(enterLogin);
        passField.addKeyListener(enterLogin);
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String pass = new String(passField.getPassword());
        if (email.equals("admin@edutrack.com") && pass.equals("admin123")) {
            errorLabel.setVisible(false);
            onLogin.run();
        } else {
            errorLabel.setVisible(true);
        }
    }
}
