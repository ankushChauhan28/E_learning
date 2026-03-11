package com.example.creative_learn.models;

public class Course {
    private int id;
    private String title;
    private String description;
    private String url;
    private int thumbnailResId;
    private int completedLessons;
    private int totalLessons;
    private boolean bookmarked;

    public Course(int id, String title, String description, String url, int thumbnailResId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.url = url;
        this.thumbnailResId = thumbnailResId;
        this.completedLessons = 0;
        this.totalLessons = 0;
        this.bookmarked = false;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getUrl() { return url; }
    public int getThumbnailResId() { return thumbnailResId; }

    public int getCompletedLessons() { return completedLessons; }
    public void setCompletedLessons(int completedLessons) { this.completedLessons = completedLessons; }

    public int getTotalLessons() { return totalLessons; }
    public void setTotalLessons(int totalLessons) { this.totalLessons = totalLessons; }

    public boolean isBookmarked() { return bookmarked; }
    public void setBookmarked(boolean bookmarked) { this.bookmarked = bookmarked; }

    public int getProgressPercent() {
        if (totalLessons == 0) return 0;
        return (completedLessons * 100) / totalLessons;
    }
}