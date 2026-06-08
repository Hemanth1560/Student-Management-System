package com.edutrack.ui;

import com.edutrack.data.DataStore;
import com.edutrack.models.*;
import com.edutrack.utils.UIUtils;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class DashboardPanel extends JPanel {
    private DataStore db = DataStore.getInstance();

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.LIGHT_BG);
        setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel top = new JPanel(new GridLayout(1, 4, 20, 0));
        top.setOpaque(false);

        top.add(statCard("\uF501", "Total Students", String.valueOf(db.getStudents().size()), new Color(238, 242, 255), UIUtils.PRIMARY));
        top.add(statCard("\uF02D", "Active Courses", String.valueOf(db.getCourses().size()), new Color(236, 253, 245), UIUtils.SUCCESS));

        int avgAtt = calcAvgAttendance();
        top.add(statCard("\uF46C", "Avg Attendance", avgAtt + "%", new Color(255, 251, 235), UIUtils.WARNING));

        int lowAtt = countLowAttendance();
        top.add(statCard("\uF071", "Low Attendance", String.valueOf(lowAtt), new Color(254, 242, 242), UIUtils.DANGER));

        add(top, BorderLayout.NORTH);

        JPanel card = UIUtils.createCard();
        card.setLayout(new BorderLayout());
        JLabel title = new JLabel("Recent Students");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        card.add(title, BorderLayout.NORTH);

        String[] cols = {"Student", "Course", "Attendance", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        List<Student> recent = new ArrayList<>(db.getStudents());
        Collections.reverse(recent);
        int count = 0;
        for (Student s : recent) {
            if (count++ >= 5) break;
            Course c = db.getCourseById(s.getCourseId());
            int att = db.getAttendancePercent(s.getId());
            model.addRow(new Object[]{
                s.getFullName(),
                c != null ? c.getName() : "-",
                att + "%",
                s.getStatus()
            });
        }

        JTable table = new JTable(model);
        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        card.add(sp, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }

    private JPanel statCard(String icon, String label, String value, Color bg, Color iconColor) {
        JPanel card = UIUtils.createCard();
        card.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 12));

        JPanel iconPanel = new JPanel();
        iconPanel.setPreferredSize(new Dimension(52, 52));
        iconPanel.setBackground(bg);
        iconPanel.setLayout(new GridBagLayout());
        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("FontAwesome", Font.PLAIN, 22));
        iconLabel.setForeground(iconColor);
        iconPanel.add(iconLabel);

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 28));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lbl.setForeground(UIUtils.GRAY);
        info.add(val);
        info.add(lbl);

        card.add(iconPanel);
        card.add(info);
        return card;
    }

    private int calcAvgAttendance() {
        if (db.getStudents().isEmpty()) return 0;
        int total = 0;
        for (Student s : db.getStudents()) total += db.getAttendancePercent(s.getId());
        return total / db.getStudents().size();
    }

    private int countLowAttendance() {
        int count = 0;
        for (Student s : db.getStudents()) {
            if (db.getAttendancePercent(s.getId()) < 75) count++;
        }
        return count;
    }

    class StatusRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel lbl = new JLabel(v.toString(), SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setOpaque(true);
            String s = v.toString();
            if (s.equals("Active")) {
                lbl.setBackground(new Color(209, 250, 229));
                lbl.setForeground(new Color(6, 95, 70));
            } else if (s.equals("Inactive")) {
                lbl.setBackground(new Color(254, 243, 199));
                lbl.setForeground(new Color(146, 64, 14));
            } else {
                lbl.setBackground(new Color(254, 226, 226));
                lbl.setForeground(new Color(153, 27, 27));
            }
            lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            return lbl;
        }
    }
}
