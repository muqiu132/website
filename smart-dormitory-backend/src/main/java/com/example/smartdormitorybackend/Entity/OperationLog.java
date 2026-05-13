package com.example.smartdormitorybackend.Entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("operation_log")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String operator;       // 操作人员
    private String action;         // 操作类型
    private String target;         // 操作对象
    private String details;        // 操作详情
    private String ip;             // IP地址

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
