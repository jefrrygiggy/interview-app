package com.interview.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatSessionVO {
    private Long id;
    private Long questionId;
    private String sessionType;
    private LocalDateTime createdAt;
}
