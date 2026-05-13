package com.example.smartdormitorybackend.Entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("alert_record")
public class AlertRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String dormitory;
    private String type;
    private Integer power;
    private LocalDate alertDate;
    private LocalDateTime createTime;
}
