package com.edutrack.models;

public class Course {
    private String id;
    private String code;
    private String name;
    private String instructor;
    private int duration;

    public Course(String id, String code, String name, String instructor, int duration) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.instructor = instructor;
        this.duration = duration;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }
}
