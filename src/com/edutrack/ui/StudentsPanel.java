package com.edutrack.ui;

import com.edutrack.data.DataStore;
import com.edutrack.models.*;
import com.edutrack.utils.UIUtils;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class StudentsPanel extends JPanel {
    private DataStore db = DataStore.getInstance();
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public StudentsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.LIGHT_BG);
        setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(300, 40));
        UIUtils.styleTextField(searchField);
        searchField.setToolTipText("Search by name, email or ID");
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

        JButton addBtn = new JButton("\uF067  Add Student");
        UIUtils.styleButton(addBtn, UIUtils.PRIMARY, UIUtils.WHITE);
        addBtn.addActionListener(e -> showStudentDialog(null));

        toolbar.add(searchWrap, BorderLayout.WEST);
        toolbar.add(addBtn, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"ID", "Student", "Email", "Course", "Phone", "Status", "Actions"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 6; }
        };
        table = new JTable(model);
        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox()));
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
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
        for (Student s : db.getStudents()) {
            if (!search.isEmpty() &&
                !s.getFullName().toLowerCase().contains(search) &&
                !s.getEmail().toLowerCase().contains(search) &&
                !s.getId().toLowerCase().contains(search)) continue;

            Course c = db.getCourseById(s.getCourseId());
            model.addRow(new Object[]{s.getId(), s.getFullName(), s.getEmail(),
                c != null ? c.getName() : "-", s.getPhone(), s.getStatus(), s.getId()});
        }
    }

    private void filter() { refreshTable(); }

    private void showStudentDialog(Student student) {
        boolean isEdit = student != null;
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isEdit ? "Edit Student" : "Add Student", true);
        dlg.setSize(480, 420);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(UIUtils.WHITE);

        JPanel body = new JPanel(new GridLayout(0, 2, 16, 12));
        body.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        body.setOpaque(false);

        JTextField fn = new JTextField(isEdit ? student.getFirstName() : "");
        JTextField ln = new JTextField(isEdit ? student.getLastName() : "");
        JTextField em = new JTextField(isEdit ? student.getEmail() : "");
        JTextField ph = new JTextField(isEdit ? student.getPhone() : "");
        JComboBox<String> courseBox = new JComboBox<>();
        for (Course c : db.getCourses()) courseBox.addItem(c.getId() + " - " + c.getName());
        if (isEdit) {
            for (int i = 0; i < courseBox.getItemCount(); i++) {
                if (courseBox.getItemAt(i).startsWith(student.getCourseId())) courseBox.setSelectedIndex(i);
            }
        }
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Active", "Inactive", "Suspended"});
        if (isEdit) statusBox.setSelectedItem(student.getStatus());

        UIUtils.styleTextField(fn); UIUtils.styleTextField(ln);
        UIUtils.styleTextField(em); UIUtils.styleTextField(ph);
        UIUtils.styleComboBox(courseBox); UIUtils.styleComboBox(statusBox);

        body.add(lbl("First Name")); body.add(fn);
        body.add(lbl("Last Name")); body.add(ln);
        body.add(lbl("Email")); body.add(em);
        body.add(lbl("Phone")); body.add(ph);
        body.add(lbl("Course")); body.add(courseBox);
        body.add(lbl("Status")); body.add(statusBox);

        dlg.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dlg.dispose());
        JButton save = new JButton("Save");
        UIUtils.styleButton(save, UIUtils.PRIMARY, UIUtils.WHITE);
        save.addActionListener(e -> {
            String cid = courseBox.getSelectedItem().toString().split(" - ")[0];
            Student s = new Student(
                isEdit ? student.getId() : "S" + System.currentTimeMillis() % 10000,
                fn.getText(), ln.getText(), em.getText(), ph.getText(), cid, statusBox.getSelectedItem().toString()
            );
            if (isEdit) db.updateStudent(s);
            else db.addStudent(s);
            refreshTable();
            dlg.dispose();
        });

        footer.add(cancel);
        footer.add(save);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(new Color(100, 116, 139));
        return l;
    }

    class StatusRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel lbl = new JLabel(v.toString(), SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setOpaque(true);
            String s = v.toString();
            if (s.equals("Active")) { lbl.setBackground(new Color(209, 250, 229)); lbl.setForeground(new Color(6, 95, 70)); }
            else if (s.equals("Inactive")) { lbl.setBackground(new Color(254, 243, 199)); lbl.setForeground(new Color(146, 64, 14)); }
            else { lbl.setBackground(new Color(254, 226, 226)); lbl.setForeground(new Color(153, 27, 27)); }
            lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            return lbl;
        }
    }

    class ButtonRenderer extends JPanel implements TableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            return makeButtons(v.toString(), false);
        }
    }

    class ButtonEditor extends AbstractCellEditor implements TableCellEditor {
        JPanel panel;
        public ButtonEditor(JCheckBox cb) {}
        public Object getCellEditorValue() { return ""; }
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int r, int c) {
            panel = makeButtons(v.toString(), true);
            return panel;
        }
    }

    private JPanel makeButtons(String id, boolean editable) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        p.setOpaque(false);
        JButton edit = iconBtn("\uF304", new Color(219, 234, 254), new Color(30, 64, 175));
        JButton del = iconBtn("\uF2ED", new Color(254, 226, 226), new Color(153, 27, 27));
        edit.addActionListener(e -> {
            Student s = db.getStudentById(id);
            if (s != null) showStudentDialog(s);
        });
        del.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete student?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                db.deleteStudent(id);
                refreshTable();
            }
        });
        p.add(edit); p.add(del);
        return p;
    }

    private JButton iconBtn(String icon, Color bg, Color fg) {
        JButton b = new JButton(icon);
        b.setFont(new Font("FontAwesome", Font.PLAIN, 12));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(32, 32));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }
}
