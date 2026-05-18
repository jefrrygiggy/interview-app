package com.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_inbox")
public class Inbox {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String content;
    private String sourceTask;
    private String status;
    private String convertedTo;
    private Long convertedId;
    private LocalDateTime createdAt;
}
