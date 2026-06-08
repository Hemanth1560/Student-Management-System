package com.edutrack.ui;

import com.edutrack.utils.UIUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton[] navButtons;
    private String[] pages = {"dashboard", "students", "courses", "attendance", "grades", "reports"};
    private String[] labels = {"Dashboard", "Students", "Courses", "Attendance", "Grades", "Reports"};
    private String[] icons = {"\uF080", "\uF501", "\uF02D", "\uF46C", "\uF005", "\uF15C"};

    public MainFrame() {
        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIUtils.LIGHT_BG);

        contentPanel.add(new DashboardPanel(), "dashboard");
        contentPanel.add(new StudentsPanel(), "students");
        contentPanel.add(new CoursesPanel(), "courses");
        contentPanel.add(new AttendancePanel(), "attendance");
        contentPanel.add(new GradesPanel(), "grades");
        contentPanel.add(new ReportsPanel(), "reports");

        add(contentPanel, BorderLayout.CENTER);
        setNavActive(0);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UIUtils.DARK);
        sidebar.setPreferredSize(new Dimension(260, 0));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 20));
        header.setBackground(UIUtils.DARK);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 30)));

        JPanel logo = new JPanel();
        logo.setPreferredSize(new Dimension(42, 42));
        logo.setBackground(UIUtils.PRIMARY);
        JLabel logoIcon = new JLabel("\uF19D", SwingConstants.CENTER);
        logoIcon.setFont(new Font("FontAwesome", Font.PLAIN, 20));
        logoIcon.setForeground(UIUtils.WHITE);
        logo.setLayout(new GridBagLayout());
        logo.add(logoIcon);

        JLabel title = new JLabel("EduTrack");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(UIUtils.WHITE);

        header.add(logo);
        header.add(title);
        sidebar.add(header, BorderLayout.NORTH);

        JPanel nav = new JPanel(new GridLayout(labels.length, 1, 0, 4));
        nav.setBackground(UIUtils.DARK);
        nav.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        navButtons = new JButton[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            JButton btn = new JButton(icons[i] + "   " + labels[i]);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btn.setForeground(new Color(255, 255, 255, 180));
            btn.setBackground(UIUtils.DARK);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.addActionListener(e -> {
                cardLayout.show(contentPanel, pages[idx]);
                setNavActive(idx);
            });
            navButtons[i] = btn;
            nav.add(btn);
        }
        sidebar.add(nav, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 16));
        footer.setBackground(UIUtils.DARK);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(255, 255, 255, 30)));

        JPanel avatar = new JPanel();
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setBackground(UIUtils.PRIMARY);
        JLabel avLabel = new JLabel("AD", SwingConstants.CENTER);
        avLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        avLabel.setForeground(UIUtils.WHITE);
        avatar.setLayout(new GridBagLayout());
        avatar.add(avLabel);

        JPanel userInfo = new JPanel(new GridLayout(2, 1));
        userInfo.setBackground(UIUtils.DARK);
        JLabel name = new JLabel("Admin User");
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));
        name.setForeground(UIUtils.WHITE);
        JLabel email = new JLabel("admin@edutrack.com");
        email.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        email.setForeground(new Color(255, 255, 255, 128));
        userInfo.add(name);
        userInfo.add(email);

        JButton logout = new JButton("\uF2F5");
        logout.setFont(new Font("FontAwesome", Font.PLAIN, 14));
        logout.setForeground(new Color(255, 255, 255, 180));
        logout.setBackground(UIUtils.DARK);
        logout.setFocusPainted(false);
        logout.setBorderPainted(false);
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> System.exit(0));

        footer.add(avatar);
        footer.add(userInfo);
        footer.add(Box.createHorizontalStrut(20));
        footer.add(logout);
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private void setNavActive(int activeIdx) {
        for (int i = 0; i < navButtons.length; i++) {
            if (i == activeIdx) {
                navButtons[i].setBackground(UIUtils.PRIMARY);
                navButtons[i].setForeground(UIUtils.WHITE);
            } else {
                navButtons[i].setBackground(UIUtils.DARK);
                navButtons[i].setForeground(new Color(255, 255, 255, 180));
            }
        }
    }
}
