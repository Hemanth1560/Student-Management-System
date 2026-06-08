package com.edutrack.ui;

import com.edutrack.data.DataStore;
import com.edutrack.models.*;
import com.edutrack.utils.UIUtils;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;

public class CoursesPanel extends JPanel {
    private DataStore db = DataStore.getInstance();
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public CoursesPanel() {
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

        JButton addBtn = new JButton("\uF067  Add Course");
        UIUtils.styleButton(addBtn, UIUtils.PRIMARY, UIUtils.WHITE);
        addBtn.addActionListener(e -> showCourseDialog(null));

        toolbar.add(searchWrap, BorderLayout.WEST);
        toolbar.add(addBtn, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"Code", "Course Name", "Instructor", "Duration", "Students", "Actions"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return c == 5; } };
        table = new JTable(model);
        UIUtils.styleTable(table);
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
        for (Course c : db.getCourses()) {
            if (!search.isEmpty() && !c.getName().toLowerCase().contains(search) &&
                !c.getCode().toLowerCase().contains(search) &&
                !c.getInstructor().toLowerCase().contains(search)) continue;
            int count = 0;
            for (Student s : db.getStudents()) if (s.getCourseId().equals(c.getId())) count++;
            model.addRow(new Object[]{c.getCode(), c.getName(), c.getInstructor(), c.getDuration() + " weeks", count + " students", c.getId()});
        }
    }

    private void filter() { refreshTable(); }

    private void showCourseDialog(Course course) {
        boolean isEdit = course != null;
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isEdit ? "Edit Course" : "Add Course", true);
        dlg.setSize(480, 320);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(UIUtils.WHITE);

        JPanel body = new JPanel(new GridLayout(0, 2, 16, 12));
        body.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        body.setOpaque(false);

        JTextField code = new JTextField(isEdit ? course.getCode() : "");
        JTextField name = new JTextField(isEdit ? course.getName() : "");
        JTextField inst = new JTextField(isEdit ? course.getInstructor() : "");
        JTextField dur = new JTextField(isEdit ? String.valueOf(course.getDuration()) : "");
        UIUtils.styleTextField(code); UIUtils.styleTextField(name);
        UIUtils.styleTextField(inst); UIUtils.styleTextField(dur);

        body.add(lbl("Course Code")); body.add(code);
        body.add(lbl("Course Name")); body.add(name);
        body.add(lbl("Instructor")); body.add(inst);
        body.add(lbl("Duration (weeks)")); body.add(dur);

        dlg.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dlg.dispose());
        JButton save = new JButton("Save");
        UIUtils.styleButton(save, UIUtils.PRIMARY, UIUtils.WHITE);
        save.addActionListener(e -> {
            Course c = new Course(
                isEdit ? course.getId() : "C" + System.currentTimeMillis() % 10000,
                code.getText(), name.getText(), inst.getText(), Integer.parseInt(dur.getText())
            );
            if (isEdit) db.updateCourse(c); else db.addCourse(c);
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

    class ButtonRenderer extends JPanel implements TableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            return makeButtons(v.toString(), false);
        }
    }

    class ButtonEditor extends AbstractCellEditor implements TableCellEditor {
        public ButtonEditor(JCheckBox cb) {}
        public Object getCellEditorValue() { return ""; }
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int r, int c) {
            return makeButtons(v.toString(), true);
        }
    }

    private JPanel makeButtons(String id, boolean editable) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        p.setOpaque(false);
        JButton edit = iconBtn("\uF304", new Color(219, 234, 254), new Color(30, 64, 175));
        JButton del = iconBtn("\uF2ED", new Color(254, 226, 226), new Color(153, 27, 27));
        edit.addActionListener(e -> {
            Course c = null;
            for (Course x : db.getCourses()) if (x.getId().equals(id)) { c = x; break; }
            if (c != null) showCourseDialog(c);
        });
        del.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete course?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) { db.deleteCourse(id); refreshTable(); }
        });
        p.add(edit); p.add(del);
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
