package com.interview.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class QuestionVO {
    private Long id;
    private Long noteId;
    private String questionText;
    private String myAnswer;
    private String aiAnswer;
    private String status;
    private String source;
    private List<String> tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
