package com.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("tb_interview_note")
public class InterviewNote {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String company;
    private String position;
    private LocalDate interviewDate;
    private Integer round;
    private String interviewerStyle;
    private Integer difficulty;
    private String result;
    private String content;
    @TableLogic
    private Integer isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
