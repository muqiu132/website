package com.example.smartdormitorybackend.Entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("feedback")
public class Feedback {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String dormitoryNo;     // 宿舍号
    private String studentName;     // 学生姓名
    private String type;            // 反馈类型: suggestion/problem/complaint/other
    private String content;         // 反馈内容
    private String contact;         // 联系方式
    private String status;          // 状态: pending/processing/resolved
    private String reply;           // 回复内容
    private LocalDateTime replyTime;// 回复时间

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
