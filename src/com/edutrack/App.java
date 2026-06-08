package com.edutrack;

import com.edutrack.ui.LoginPanel;
import com.edutrack.ui.MainFrame;
import java.awt.*;
import javax.swing.*;

public class App {
    @SuppressWarnings({"UseSpecificCatch", "CallToPrintStackTrace"})
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("Table.gridColor", new Color(241, 245, 249));
        UIManager.put("Table.selectionBackground", new Color(238, 242, 255));
        UIManager.put("Table.selectionForeground", new Color(30, 41, 59));

        SwingUtilities.invokeLater(() -> {
            JFrame loginFrame = new JFrame("Student Management System - Login");
            loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            loginFrame.setSize(1280, 800);
            loginFrame.setLocationRelativeTo(null);
            loginFrame.setContentPane(new LoginPanel(() -> {
                loginFrame.dispose();
                MainFrame main = new MainFrame();
                main.setVisible(true);
            }));
            loginFrame.setVisible(true);
        });
    }
}
