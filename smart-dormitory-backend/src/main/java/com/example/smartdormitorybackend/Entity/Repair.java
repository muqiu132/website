package com.example.smartdormitorybackend.Entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("repair")
public class Repair {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String studentName;
    private String dormitoryNo;
    private String description;
    private String phone;
    private String images;
    private String status;
    private String worker;
    private String workerPhone;
    private String type;  // 故障类型

    @TableField("scheduled_time")
    private LocalDateTime scheduledTime;

    @TableField("assign_time")
    private LocalDateTime assignTime;

    @TableField("complete_time")
    private LocalDateTime completeTime;

    @TableField("repair_result")
    private String result;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
