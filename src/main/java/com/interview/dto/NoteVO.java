package com.interview.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class NoteVO {
    private Long id;
    private String company;
    private String position;
    private LocalDate interviewDate;
    private Integer round;
    private String interviewerStyle;
    private Integer difficulty;
    private String result;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
