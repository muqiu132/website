package com.example.smartdormitorybackend.Entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("worker")
public class Worker {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String phone;
    private String specialty;
    private String status;        // 确保有这个字段
    private String currentTask;   // 确保有这个字段
    private LocalDateTime createTime;
}
