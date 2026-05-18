package com.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_pomodoro")
public class Pomodoro {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sessionId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer completed;
    private String summary;
    private LocalDateTime createdAt;
}
