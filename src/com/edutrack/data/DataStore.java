package com.edutrack.data;

import com.edutrack.models.*;
import java.util.*;

public class DataStore {
    private static DataStore instance;
    private List<Student> students = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();
    private List<Grade> grades = new ArrayList<>();
    private Map<String, Map<Integer, Map<Integer, String>>> attendance = new HashMap<>();

    private DataStore() {
        seedData();
    }

    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    private void seedData() {
        courses.add(new Course("C001", "CS101", "Computer Science Fundamentals", "Dr. Sarah Johnson", 12));
        courses.add(new Course("C002", "MATH201", "Advanced Mathematics", "Prof. Michael Chen", 16));
        courses.add(new Course("C003", "PHY301", "Physics - Mechanics", "Dr. Emily Davis", 14));
        courses.add(new Course("C004", "ENG102", "English Literature", "Prof. Robert Wilson", 10));

        students.add(new Student("S001", "Alice", "Anderson", "alice.a@student.edu", "555-0101", "C001", "Active"));
        students.add(new Student("S002", "Bob", "Brown", "bob.b@student.edu", "555-0102", "C001", "Active"));
        students.add(new Student("S003", "Charlie", "Clark", "charlie.c@student.edu", "555-0103", "C002", "Active"));
        students.add(new Student("S004", "Diana", "Davis", "diana.d@student.edu", "555-0104", "C002", "Inactive"));
        students.add(new Student("S005", "Eve", "Evans", "eve.e@student.edu", "555-0105", "C003", "Active"));
        students.add(new Student("S006", "Frank", "Foster", "frank.f@student.edu", "555-0106", "C003", "Active"));
        students.add(new Student("S007", "Grace", "Garcia", "grace.g@student.edu", "555-0107", "C004", "Active"));
        students.add(new Student("S008", "Henry", "Harris", "henry.h@student.edu", "555-0108", "C004", "Suspended"));

        Random rand = new Random(42);
        for (Student s : students) {
            Map<Integer, Map<Integer, String>> studentAtt = new HashMap<>();
            for (int m = 0; m < 12; m++) {
                Map<Integer, String> month = new HashMap<>();
                int days = getDaysInMonth(2024, m);
                for (int d = 1; d <= days; d++) {
                    double r = rand.nextDouble();
                    if (r > 0.15) {
                        month.put(d, rand.nextDouble() > 0.1 ? "present" : "leave");
                    } else {
                        month.put(d, "absent");
                    }
                }
                studentAtt.put(m, month);
            }
            attendance.put(s.getId(), studentAtt);
        }

        grades.add(new Grade("G001", "S001", "C001", "Mid Term", 85));
        grades.add(new Grade("G002", "S001", "C001", "Final", 92));
        grades.add(new Grade("G003", "S002", "C001", "Mid Term", 78));
        grades.add(new Grade("G004", "S003", "C002", "Quiz 1", 88));
        grades.add(new Grade("G005", "S003", "C002", "Mid Term", 91));
        grades.add(new Grade("G006", "S005", "C003", "Lab Test", 76));
        grades.add(new Grade("G007", "S006", "C003", "Lab Test", 82));
        grades.add(new Grade("G008", "S007", "C004", "Essay", 95));
    }

    private int getDaysInMonth(int year, int month) {
        return new GregorianCalendar(year, month, 1).getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    public List<Student> getStudents() { return students; }
    public List<Course> getCourses() { return courses; }
    public List<Grade> getGrades() { return grades; }
    public Map<String, Map<Integer, Map<Integer, String>>> getAttendance() { return attendance; }

    public void addStudent(Student s) { students.add(s); }
    public void updateStudent(Student s) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId().equals(s.getId())) { students.set(i, s); return; }
        }
    }
    public void deleteStudent(String id) {
        students.removeIf(s -> s.getId().equals(id));
        attendance.remove(id);
        grades.removeIf(g -> g.getStudentId().equals(id));
    }

    public void addCourse(Course c) { courses.add(c); }
    public void updateCourse(Course c) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId().equals(c.getId())) { courses.set(i, c); return; }
        }
    }
    public void deleteCourse(String id) {
        courses.removeIf(c -> c.getId().equals(id));
        for (Student s : students) { if (s.getCourseId().equals(id)) s.setCourseId(""); }
    }

    public void addGrade(Grade g) { grades.add(g); }
    public void deleteGrade(String id) { grades.removeIf(g -> g.getId().equals(id)); }

    public void toggleAttendance(String studentId, int month, int day) {
        Map<Integer, Map<Integer, String>> studentAtt = attendance.computeIfAbsent(studentId, k -> new HashMap<>());
        Map<Integer, String> monthAtt = studentAtt.computeIfAbsent(month, k -> new HashMap<>());
        String current = monthAtt.getOrDefault(day, "empty");
        Map<String, String> cycle = new HashMap<>();
        cycle.put("empty", "present");
        cycle.put("present", "absent");
        cycle.put("absent", "leave");
        cycle.put("leave", "empty");
        monthAtt.put(day, cycle.get(current));
    }

    public int getAttendancePercent(String studentId) {
        Map<Integer, Map<Integer, String>> studentAtt = attendance.get(studentId);
        if (studentAtt == null) return 0;
        int total = 0, present = 0;
        for (Map<Integer, String> month : studentAtt.values()) {
            for (String status : month.values()) {
                total++;
                if (status.equals("present") || status.equals("leave")) present++;
            }
        }
        return total == 0 ? 0 : (present * 100 / total);
    }

    public Course getCourseById(String id) {
        for (Course c : courses) if (c.getId().equals(id)) return c;
        return null;
    }

    public Student getStudentById(String id) {
        for (Student s : students) if (s.getId().equals(id)) return s;
        return null;
    }
}
