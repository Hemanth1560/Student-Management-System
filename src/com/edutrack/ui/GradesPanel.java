package com.edutrack.ui;

import com.edutrack.data.DataStore;
import com.edutrack.models.*;
import com.edutrack.utils.UIUtils;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;

public class GradesPanel extends JPanel {
    private DataStore db = DataStore.getInstance();
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public GradesPanel() {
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

        JButton addBtn = new JButton("\uF067  Add Grade");
        UIUtils.styleButton(addBtn, UIUtils.PRIMARY, UIUtils.WHITE);
        addBtn.addActionListener(e -> showGradeDialog());

        toolbar.add(searchWrap, BorderLayout.WEST);
        toolbar.add(addBtn, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"Student", "Course", "Exam", "Score", "Grade", "Actions"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return c == 5; } };
        table = new JTable(model);
        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(new GradeRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox()));
        table.setRowHeight(48);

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
        for (Grade g : db.getGrades()) {
            Student s = db.getStudentById(g.getStudentId());
            if (s == null) continue;
            if (!search.isEmpty() && !s.getFullName().toLowerCase().contains(search)) continue;
            Course c = db.getCourseById(g.getCourseId());
            model.addRow(new Object[]{s.getFullName(), c != null ? c.getName() : "-", g.getExam(), g.getScore(), g.getLetterGrade(), g.getId()});
        }
    }

    private void filter() { refreshTable(); }

    private void showGradeDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Grade", true);
        dlg.setSize(480, 320);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(UIUtils.WHITE);

        JPanel body = new JPanel(new GridLayout(0, 2, 16, 12));
        body.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        body.setOpaque(false);

        JComboBox<String> stuBox = new JComboBox<>();
        for (Student s : db.getStudents()) stuBox.addItem(s.getId() + " - " + s.getFullName());
        JComboBox<String> courseBox = new JComboBox<>();
        for (Course c : db.getCourses()) courseBox.addItem(c.getId() + " - " + c.getName());
        JTextField exam = new JTextField();
        JTextField score = new JTextField();
        UIUtils.styleComboBox(stuBox); UIUtils.styleComboBox(courseBox);
        UIUtils.styleTextField(exam); UIUtils.styleTextField(score);

        body.add(lbl("Student")); body.add(stuBox);
        body.add(lbl("Course")); body.add(courseBox);
        body.add(lbl("Exam Name")); body.add(exam);
        body.add(lbl("Score (0-100)")); body.add(score);

        dlg.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dlg.dispose());
        JButton save = new JButton("Save");
        UIUtils.styleButton(save, UIUtils.PRIMARY, UIUtils.WHITE);
        save.addActionListener(e -> {
            String sid = stuBox.getSelectedItem().toString().split(" - ")[0];
            String cid = courseBox.getSelectedItem().toString().split(" - ")[0];
            Grade g = new Grade("G" + System.currentTimeMillis() % 10000, sid, cid, exam.getText(), Integer.parseInt(score.getText()));
            db.addGrade(g);
            refreshTable();
            dlg.dispose();
        });
        footer.add(cancel); footer.add(save);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(new Color(100, 116, 139));
        return l;
    }

    class GradeRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel lbl = new JLabel(v.toString(), SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setOpaque(true);
            String g = v.toString();
            if (g.equals("A")) { lbl.setBackground(new Color(209, 250, 229)); lbl.setForeground(new Color(6, 95, 70)); }
            else if (g.equals("F")) { lbl.setBackground(new Color(254, 226, 226)); lbl.setForeground(new Color(153, 27, 27)); }
            else { lbl.setBackground(new Color(219, 234, 254)); lbl.setForeground(new Color(30, 64, 175)); }
            lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            return lbl;
        }
    }

    class ButtonRenderer extends JPanel implements TableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            return makeButton(v.toString(), false);
        }
    }

    class ButtonEditor extends AbstractCellEditor implements TableCellEditor {
        public ButtonEditor(JCheckBox cb) {}
        public Object getCellEditorValue() { return ""; }
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int r, int c) {
            return makeButton(v.toString(), true);
        }
    }

    private JPanel makeButton(String id, boolean editable) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        p.setOpaque(false);
        JButton del = iconBtn("\uF2ED", new Color(254, 226, 226), new Color(153, 27, 27));
        del.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete grade?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) { db.deleteGrade(id); refreshTable(); }
        });
        p.add(del);
        return p;
    }

    private JButton iconBtn(String icon, Color bg, Color fg) {
        JButton b = new JButton(icon);
        b.setFont(new Font("FontAwesome", Font.PLAIN, 12));
        b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(32, 32));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }
}
