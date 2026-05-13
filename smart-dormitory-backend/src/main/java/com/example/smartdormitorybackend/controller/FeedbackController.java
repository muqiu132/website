package com.example.smartdormitorybackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.smartdormitorybackend.Entity.Feedback;
import com.example.smartdormitorybackend.dormitory.mapper.FeedbackMapper;
import com.example.smartdormitorybackend.dormitory.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = "http://106.12.190.147:8888", allowCredentials = "true")
public class FeedbackController {

    @Autowired
    private FeedbackMapper feedbackMapper;

    // 获取所有反馈
    @GetMapping
    public Result getFeedbackList() {
        List<Feedback> list = feedbackMapper.selectList(null);
        return Result.success(list);
    }

    // 处理反馈（回复）
    @PutMapping("/{id}/process")
    public Result processFeedback(@PathVariable Long id, @RequestBody Map<String, String> data) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback != null) {
            feedback.setStatus("processing");
            feedback.setReply(data.get("reply"));
            feedback.setReplyTime(LocalDateTime.now());
            feedbackMapper.updateById(feedback);
        }
        return Result.success(null);
    }
    // 采纳/解决反馈
    @PutMapping("/{id}/resolve")
    public Result resolveFeedback(@PathVariable Long id) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback != null) {
            feedback.setStatus("resolved");
            feedbackMapper.updateById(feedback);
        }
        return Result.success(null);
    }

    // 删除反馈（只有已解决的才能删除）
    @DeleteMapping("/{id}")
    public Result deleteFeedback(@PathVariable Long id) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback != null && "resolved".equals(feedback.getStatus())) {
            feedbackMapper.deleteById(id);
            return Result.success(null);
        }
        return Result.error("只有已解决的反馈才能删除");
    }
    // 添加反馈（学生提交）
    @PostMapping
    public Result addFeedback(@RequestBody Map<String, String> feedbackData) {
        Feedback feedback = new Feedback();
        feedback.setDormitoryNo(feedbackData.get("dormitoryNo"));
        feedback.setStudentName(feedbackData.get("studentName"));
        feedback.setType(feedbackData.get("type"));
        feedback.setContent(feedbackData.get("content"));
        feedback.setContact(feedbackData.get("contact"));
        feedback.setStatus("pending");
        feedback.setCreateTime(LocalDateTime.now());
        feedbackMapper.insert(feedback);
        return Result.success(feedback);
    }

    // 获取某个宿舍的反馈记录
    @GetMapping("/dormitory/{dormitoryNo}")
    public Result getFeedbackByDormitory(@PathVariable String dormitoryNo) {
        List<Feedback> list = feedbackMapper.selectList(
                new LambdaQueryWrapper<Feedback>()
                        .eq(Feedback::getDormitoryNo, dormitoryNo)
                        .orderByDesc(Feedback::getCreateTime)
        );
        return Result.success(list);
    }

}
