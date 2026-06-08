package com.edutrack.ui;

import com.edutrack.data.DataStore;
import com.edutrack.models.*;
import com.edutrack.utils.UIUtils;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class ReportsPanel extends JPanel {
    private DataStore db = DataStore.getInstance();

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.LIGHT_BG);
        setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel top = new JPanel(new GridLayout(1, 3, 20, 0));
        top.setOpaque(false);

        List<Integer> scores = new ArrayList<>();
        for (Grade g : db.getGrades()) scores.add(g.getScore());
        double avg = scores.isEmpty() ? 0 : scores.stream().mapToInt(Integer::intValue).average().getAsDouble();

        String topStudent = "-";
        double topAvg = 0;
        Map<String, List<Integer>> stuScores = new HashMap<>();
        for (Grade g : db.getGrades()) {
            stuScores.computeIfAbsent(g.getStudentId(), k -> new ArrayList<>()).add(g.getScore());
        }
        for (Map.Entry<String, List<Integer>> e : stuScores.entrySet()) {
            double a = e.getValue().stream().mapToInt(Integer::intValue).average().getAsDouble();
            if (a > topAvg) {
                topAvg = a;
                Student s = db.getStudentById(e.getKey());
                topStudent = s != null ? s.getFullName() : "-";
            }
        }

        long passCount = scores.stream().filter(s -> s >= 60).count();
        int passRate = scores.isEmpty() ? 0 : (int)(passCount * 100 / scores.size());

        top.add(statCard("\uF201", "Average Score", String.format("%.1f", avg), new Color(238, 242, 255), UIUtils.PRIMARY));
        top.add(statCard("\uF091", "Top Student", topStudent, new Color(236, 253, 245), UIUtils.SUCCESS));
        top.add(statCard("\uF295", "Pass Rate", passRate + "%", new Color(255, 251, 235), UIUtils.WARNING));

        add(top, BorderLayout.NORTH);

        JPanel card = UIUtils.createCard();
        card.setLayout(new BorderLayout());
        JLabel title = new JLabel("Course Performance");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        card.add(title, BorderLayout.NORTH);

        JPanel chartPanel = new JPanel(new GridLayout(1, 0, 20, 0));
        chartPanel.setOpaque(false);

        double maxAvg = 1;
        List<CourseAvg> avgs = new ArrayList<>();
        for (Course c : db.getCourses()) {
            List<Grade> cg = new ArrayList<>();
            for (Grade g : db.getGrades()) if (g.getCourseId().equals(c.getId())) cg.add(g);
            double ca = cg.isEmpty() ? 0 : cg.stream().mapToInt(Grade::getScore).average().getAsDouble();
            avgs.add(new CourseAvg(c.getCode(), ca));
            if (ca > maxAvg) maxAvg = ca;
        }

        for (CourseAvg ca : avgs) {
            chartPanel.add(createBar(ca.code, ca.avg, maxAvg));
        }

        card.add(chartPanel, BorderLayout.CENTER);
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
        val.setFont(new Font("Segoe UI", Font.BOLD, 24));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lbl.setForeground(UIUtils.GRAY);
        info.add(val);
        info.add(lbl);

        card.add(iconPanel);
        card.add(info);
        return card;
    }

    private JPanel createBar(String label, double value, double max) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        int height = (int)((value / max) * 200);
        if (height < 4) height = 4;

        JPanel bar = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, getHeight(), UIUtils.PRIMARY, 0, 0, new Color(6, 182, 212));
                g2.setPaint(gp);
                int w = getWidth();
                int h = getHeight();
                int barH = (int)((value / max) * h);
                g2.fillRoundRect(w/2 - 20, h - barH, 40, barH, 8, 8);
            }
        };
        bar.setPreferredSize(new Dimension(80, 200));
        bar.setOpaque(false);

        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(UIUtils.GRAY);

        JLabel val = new JLabel((int)value + "%", SwingConstants.CENTER);
        val.setFont(new Font("Segoe UI", Font.BOLD, 14));
        val.setForeground(UIUtils.DARK);

        p.add(val, BorderLayout.NORTH);
        p.add(bar, BorderLayout.CENTER);
        p.add(lbl, BorderLayout.SOUTH);
        return p;
    }

    class CourseAvg {
        String code;
        double avg;
        CourseAvg(String c, double a) { code = c; avg = a; }
    }
}
