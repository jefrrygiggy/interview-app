package com.interview.model;

import com.google.gson.annotations.SerializedName;

public class DailyLog {
    @SerializedName("id") private Long id;
    @SerializedName("logDate") private String logDate;
    @SerializedName("focusMinutes") private Integer focusMinutes;
    @SerializedName("pomodoroCount") private Integer pomodoroCount;
    @SerializedName("reviewCount") private Integer reviewCount;
    @SerializedName("newQuestionCount") private Integer newQuestionCount;
    @SerializedName("interruptCount") private Integer interruptCount;
    @SerializedName("aiComment") private String aiComment;

    public Long getId() { return id; }
    public String getLogDate() { return logDate; }
    public Integer getFocusMinutes() { return focusMinutes; }
    public Integer getPomodoroCount() { return pomodoroCount; }
    public Integer getReviewCount() { return reviewCount; }
    public Integer getNewQuestionCount() { return newQuestionCount; }
    public Integer getInterruptCount() { return interruptCount; }
    public String getAiComment() { return aiComment; }
}
