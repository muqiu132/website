package com.example.smartdormitorybackend.Entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("dormitory")
public class Dormitory {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String building;      // 楼栋
    private Integer floor;         // 楼层
    private String room;           // 宿舍号
    private Integer power;         // 当前功率(W)
    private BigDecimal balance;    // 电费余额
    private String status;         // 状态: normal/low/warning/danger
    private String college;        // 所属学院
    private String className;      // 班级
    private String counselor;      // 辅导员

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField("counselor_phone")
    private String counselorPhone;

    @TableField("created_date")
    private LocalDate createdDate;
}
