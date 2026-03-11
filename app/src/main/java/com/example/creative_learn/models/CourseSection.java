package com.example.creative_learn.models;

public class CourseSection {
    private String title;
    private String description;

    public CourseSection(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
} 