package com.example.smartdormitorybackend.Entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("device_library")
public class DeviceLibrary {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer power;
    private String addedBy;
    private LocalDateTime addTime;
    private LocalDateTime createTime;
}
