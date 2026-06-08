package com.edutrack.ui;

import com.edutrack.data.DataStore;
import com.edutrack.models.*;
import com.edutrack.utils.UIUtils;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

public class AttendancePanel extends JPanel {
    private DataStore db = DataStore.getInstance();
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;
    private JComboBox<String> monthBox;
    private int selectedMonth = 11;

    public AttendancePanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.LIGHT_BG);
        setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(300, 40));
        UIUtils.styleTextField(searchField);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });

        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setOpaque(false);
        JLabel searchIcon = new JLabel("\uF002");
        searchIcon.setFont(new Font("FontAwesome", Font.PLAIN, 14));
        searchIcon.setForeground(UIUtils.GRAY);
        searchIcon.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
        searchWrap.add(searchIcon, BorderLayout.WEST);
        searchWrap.add(searchField, BorderLayout.CENTER);

        String[] months = {"January","February","March","April","May","June","July","August","September","October","November","December"};
        monthBox = new JComboBox<>(months);
        monthBox.setSelectedIndex(11);
        UIUtils.styleComboBox(monthBox);
        monthBox.addActionListener(e -> {
            selectedMonth = monthBox.getSelectedIndex();
            refreshTable();
        });

        toolbar.add(searchWrap, BorderLayout.WEST);
        toolbar.add(monthBox, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"Student", "Course", "Attendance %", "Monthly View"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(model);
        UIUtils.styleTable(table);
        table.setRowHeight(80);
        table.getColumnModel().getColumn(3).setCellRenderer(new CalendarRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(new ProgressRenderer());

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(UIUtils.WHITE);

        JPanel card = UIUtils.createCard();
        card.setLayout(new BorderLayout());
        card.add(sp, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        String search = searchField.getText().toLowerCase();
        for (Student s : db.getStudents()) {
            if (!search.isEmpty() && !s.getFullName().toLowerCase().contains(search)) continue;
            Course c = db.getCourseById(s.getCourseId());
            int pct = db.getAttendancePercent(s.getId());
            model.addRow(new Object[]{s.getFullName(), c != null ? c.getName() : "-", pct, s.getId()});
        }
    }

    private void filter() { refreshTable(); }

    class ProgressRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            int pct = (Integer) v;
            JPanel p = new JPanel(new BorderLayout());
            p.setOpaque(false);
            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue(pct);
            bar.setString(pct + "%");
            bar.setStringPainted(true);
            bar.setForeground(pct > 75 ? UIUtils.SUCCESS : pct > 50 ? UIUtils.WARNING : UIUtils.DANGER);
            bar.setBackground(new Color(226, 232, 240));
            bar.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            p.add(bar, BorderLayout.CENTER);
            return p;
        }
    }

    class CalendarRenderer extends JPanel implements TableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            String sid = v.toString();
            JPanel panel = new JPanel(new GridLayout(0, 7, 4, 4));
            panel.setOpaque(false);
            Map<Integer, Map<Integer, String>> att = db.getAttendance().get(sid);
            Map<Integer, String> month = att != null ? att.getOrDefault(selectedMonth, new HashMap<>()) : new HashMap<>();
            int days = new GregorianCalendar(2024, selectedMonth, 1).getActualMaximum(Calendar.DAY_OF_MONTH);
            for (int d = 1; d <= days; d++) {
                String status = month.getOrDefault(d, "empty");
                JLabel day = new JLabel(String.valueOf(d), SwingConstants.CENTER);
                day.setFont(new Font("Segoe UI", Font.BOLD, 10));
                day.setOpaque(true);
                day.setPreferredSize(new Dimension(28, 28));
                if (status.equals("present")) { day.setBackground(new Color(209, 250, 229)); day.setForeground(new Color(6, 95, 70)); }
                else if (status.equals("absent")) { day.setBackground(new Color(254, 226, 226)); day.setForeground(new Color(153, 27, 27)); }
                else if (status.equals("leave")) { day.setBackground(new Color(254, 243, 199)); day.setForeground(new Color(146, 64, 14)); }
                else { day.setBackground(new Color(241, 245, 249)); day.setForeground(new Color(203, 213, 225)); }
                day.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
                panel.add(day);
            }
            return panel;
        }
    }
}
