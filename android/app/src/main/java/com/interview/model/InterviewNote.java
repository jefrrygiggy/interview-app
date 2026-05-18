package com.interview.model;

import com.google.gson.annotations.SerializedName;

public class InterviewNote {
    @SerializedName("id") private Long id;
    @SerializedName("company") private String company;
    @SerializedName("position") private String position;
    @SerializedName("interviewDate") private String interviewDate;
    @SerializedName("round") private Integer round;
    @SerializedName("difficulty") private Integer difficulty;
    @SerializedName("result") private String result;
    @SerializedName("content") private String content;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCompany() { return company; }
    public void setCompany(String v) { this.company = v; }
    public String getPosition() { return position; }
    public void setPosition(String v) { this.position = v; }
    public String getInterviewDate() { return interviewDate; }
    public void setInterviewDate(String v) { this.interviewDate = v; }
    public Integer getRound() { return round; }
    public void setRound(Integer v) { this.round = v; }
    public Integer getDifficulty() { return difficulty; }
    public void setDifficulty(Integer v) { this.difficulty = v; }
    public String getResult() { return result; }
    public void setResult(String v) { this.result = v; }
    public String getContent() { return content; }
    public void setContent(String v) { this.content = v; }
}
