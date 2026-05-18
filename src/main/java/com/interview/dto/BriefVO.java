package com.interview.dto;

import lombok.Data;

@Data
public class BriefVO {
    private Long todayReviewCount;
    private Long daysUntilInterview;
    private Long yesterdayNewUnknown;
    private String aiSuggestedPath;
}
