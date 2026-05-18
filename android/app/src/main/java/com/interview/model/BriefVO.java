package com.interview.model;

import com.google.gson.annotations.SerializedName;

public class BriefVO {
    @SerializedName("todayReviewCount") private Long todayReviewCount;
    @SerializedName("daysUntilInterview") private Long daysUntilInterview;
    @SerializedName("yesterdayNewUnknown") private Long yesterdayNewUnknown;
    @SerializedName("aiSuggestedPath") private String aiSuggestedPath;

    public Long getTodayReviewCount() { return todayReviewCount; }
    public Long getDaysUntilInterview() { return daysUntilInterview; }
    public Long getYesterdayNewUnknown() { return yesterdayNewUnknown; }
    public String getAiSuggestedPath() { return aiSuggestedPath; }
}
