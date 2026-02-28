package com.example.sahay.models;

import com.google.firebase.Timestamp;
import java.util.List;

public class JobDetails {
    private String jobDescription;
    private int experience;
    private List<String> workType;
    private double ratingAverage;
    private int ratingTotalCount;
    private int jobsCompleted;
    private int responseTime;
    private Timestamp createdAt;

    public JobDetails() {
        // Required for Firestore
    }

    public JobDetails(String jobDescription, int experience, List<String> workType, double ratingAverage, int ratingTotalCount, int jobsCompleted, int responseTime, Timestamp createdAt) {
        this.jobDescription = jobDescription;
        this.experience = experience;
        this.workType = workType;
        this.ratingAverage = ratingAverage;
        this.ratingTotalCount = ratingTotalCount;
        this.jobsCompleted = jobsCompleted;
        this.responseTime = responseTime;
        this.createdAt = createdAt;
    }

    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }

    public int getExperience() { return experience; }
    public void setExperience(int experience) { this.experience = experience; }

    public List<String> getWorkType() { return workType; }
    public void setWorkType(List<String> workType) { this.workType = workType; }

    public double getRatingAverage() { return ratingAverage; }
    public void setRatingAverage(double ratingAverage) { this.ratingAverage = ratingAverage; }

    public int getRatingTotalCount() { return ratingTotalCount; }
    public void setRatingTotalCount(int ratingTotalCount) { this.ratingTotalCount = ratingTotalCount; }

    public int getJobsCompleted() { return jobsCompleted; }
    public void setJobsCompleted(int jobsCompleted) { this.jobsCompleted = jobsCompleted; }

    public int getResponseTime() { return responseTime; }
    public void setResponseTime(int responseTime) { this.responseTime = responseTime; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
