package com.interview.model;

import com.google.gson.annotations.SerializedName;

public class Inbox {
    @SerializedName("id") private Long id;
    @SerializedName("content") private String content;
    @SerializedName("sourceTask") private String sourceTask;
    @SerializedName("status") private String status;
    @SerializedName("convertedTo") private String convertedTo;
    @SerializedName("createdAt") private String createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getContent() { return content; }
    public void setContent(String v) { this.content = v; }
    public String getSourceTask() { return sourceTask; }
    public String getStatus() { return status; }
    public String getConvertedTo() { return convertedTo; }
    public String getCreatedAt() { return createdAt; }
}
