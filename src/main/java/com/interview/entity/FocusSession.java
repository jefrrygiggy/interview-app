package com.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_focus_session")
public class FocusSession {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String taskType;
    private String taskDesc;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer durationMinutes;
    private Integer pomodoroCount;
    private String status;
    private LocalDateTime createdAt;
}
