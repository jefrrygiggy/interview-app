package com.interview.model;

import com.google.gson.annotations.SerializedName;

public class ChatMessage {
    @SerializedName("id") private Long id;
    @SerializedName("sessionId") private Long sessionId;
    @SerializedName("role") private String role;
    @SerializedName("content") private String content;
    @SerializedName("createdAt") private String createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String v) { this.createdAt = v; }
}
