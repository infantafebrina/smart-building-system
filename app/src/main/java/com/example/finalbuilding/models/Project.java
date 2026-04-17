package com.example.finalbuilding.models;

public class Project {
    private int id;
    private String name;
    private String location;
    private int progress;
    private String description;

    public Project(int id, String name, String location, int progress, String description) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.progress = progress;
        this.description = description;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public int getProgress() { return progress; }
    public String getDescription() { return description; }
}
