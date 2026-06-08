package com.edutrack.models;

public class Student {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String courseId;
    private String status;

    public Student(String id, String firstName, String lastName, String email, String phone, String courseId, String status) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.courseId = courseId;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getFullName() { return firstName + " " + lastName; }

    public String getInitials() {
        return (firstName.length() > 0 ? firstName.substring(0, 1) : "") +
               (lastName.length() > 0 ? lastName.substring(0, 1) : "");
    }
}
