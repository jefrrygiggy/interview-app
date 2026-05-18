package com.interview.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Question {
    @SerializedName("id") private Long id;
    @SerializedName("noteId") private Long noteId;
    @SerializedName("questionText") private String questionText;
    @SerializedName("myAnswer") private String myAnswer;
    @SerializedName("aiAnswer") private String aiAnswer;
    @SerializedName("status") private String status;
    @SerializedName("source") private String source;
    @SerializedName("tags") private List<String> tags;
    @SerializedName("createdAt") private String createdAt;

    public Long getId() { return id; }
    public String getQuestionText() { return questionText; }
    public String getMyAnswer() { return myAnswer; }
    public String getAiAnswer() { return aiAnswer; }
    public String getStatus() { return status; }
    public String getSource() { return source; }
    public List<String> getTags() { return tags; }
    public String getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setQuestionText(String v) { this.questionText = v; }
    public void setMyAnswer(String v) { this.myAnswer = v; }
    public void setAiAnswer(String v) { this.aiAnswer = v; }
    public void setStatus(String v) { this.status = v; }
    public void setSource(String v) { this.source = v; }
    public void setTags(List<String> v) { this.tags = v; }
    public void setCreatedAt(String v) { this.createdAt = v; }
}
