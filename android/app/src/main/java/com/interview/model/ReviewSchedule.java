package com.interview.model;

import com.google.gson.annotations.SerializedName;

public class ReviewSchedule {
    @SerializedName("id") private Long id;
    @SerializedName("questionId") private Long questionId;
    @SerializedName("reviewCount") private Integer reviewCount;
    @SerializedName("nextReviewDate") private String nextReviewDate;
    @SerializedName("status") private String status;

    public Long getId() { return id; }
    public Long getQuestionId() { return questionId; }
    public Integer getReviewCount() { return reviewCount; }
    public String getNextReviewDate() { return nextReviewDate; }
    public String getStatus() { return status; }
}
