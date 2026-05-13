package com.example.smartdormitorybackend.Entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("electricity_bill")
public class ElectricityBill {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String dormitoryNo;
    private Integer year;
    private Integer month;
    private BigDecimal totalPower;
    private BigDecimal totalCost;
    private BigDecimal avgDaily;
    private Integer days;
    private LocalDateTime createTime;
}
