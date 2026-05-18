package com.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("tb_daily_log")
public class DailyLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDate logDate;
    private Integer focusMinutes;
    private Integer pomodoroCount;
    private Integer reviewCount;
    private Integer newQuestionCount;
    private Integer interruptCount;
    private String aiComment;
    private LocalDateTime createdAt;
}
