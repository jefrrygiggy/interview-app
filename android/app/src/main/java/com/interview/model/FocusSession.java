package com.interview.model;

import com.google.gson.annotations.SerializedName;

public class FocusSession {
    @SerializedName("id") private Long id;
    @SerializedName("taskType") private String taskType;
    @SerializedName("taskDesc") private String taskDesc;
    @SerializedName("startTime") private String startTime;
    @SerializedName("status") private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTaskType() { return taskType; }
    public void setTaskType(String v) { this.taskType = v; }
    public String getTaskDesc() { return taskDesc; }
    public void setTaskDesc(String v) { this.taskDesc = v; }
    public String getStartTime() { return startTime; }
    public String getStatus() { return status; }
}
