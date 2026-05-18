package com.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_focus_interrupt")
public class FocusInterrupt {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sessionId;
    private String fromTask;
    private String toTask;
    private String reason;
    private LocalDateTime interruptedAt;
}
