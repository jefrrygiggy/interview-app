package com.interview.model;

import com.google.gson.annotations.SerializedName;

public class ChatSession {
    @SerializedName("id") private Long id;
    @SerializedName("questionId") private Long questionId;
    @SerializedName("sessionType") private String sessionType;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long v) { this.questionId = v; }
    public String getSessionType() { return sessionType; }
    public void setSessionType(String v) { this.sessionType = v; }
}
