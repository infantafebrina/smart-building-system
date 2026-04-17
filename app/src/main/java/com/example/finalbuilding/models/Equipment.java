package com.example.finalbuilding.models;

public class Equipment {
    private int id;
    private String name;
    private int totalCount;
    private int workingCount;
    private int projectId;

    public Equipment(int id, String name, int totalCount, int workingCount, int projectId) {
        this.id = id;
        this.name = name;
        this.totalCount = totalCount;
        this.workingCount = workingCount;
        this.projectId = projectId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getTotalCount() { return totalCount; }
    public int getWorkingCount() { return workingCount; }
    public int getProjectId() { return projectId; }
}
