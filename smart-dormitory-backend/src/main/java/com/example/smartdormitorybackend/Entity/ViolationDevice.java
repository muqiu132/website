package com.example.smartdormitorybackend.Entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("violation_device")
public class ViolationDevice {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer power;
    private String risk;
    private LocalDateTime createTime;
}
