package com.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("tb_reminder")
public class Reminder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String content;
    private LocalTime remindTime;
    private String repeatType;
    private String repeatDays;
    private Integer isActive;
    @TableLogic
    private Integer isDeleted;
    private LocalDateTime createdAt;
}
