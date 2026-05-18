package com.interview.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InboxVO {
    private Long id;
    private String content;
    private String sourceTask;
    private String status;
    private String convertedTo;
    private Long convertedId;
    private LocalDateTime createdAt;
}
