package com.example.smartdormitorybackend.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.example.smartdormitorybackend.Entity.OperationLog;
import com.example.smartdormitorybackend.dormitory.mapper.OperationLogMapper;
import com.example.smartdormitorybackend.dormitory.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/operation-logs")
@CrossOrigin(origins = "http://106.12.190.147:8888", allowCredentials = "true")
public class OperationLogController {

    @Autowired
    private OperationLogMapper operationLogMapper;

    // 获取操作日志列表（带筛选）
    @GetMapping
    public Result getLogs(@RequestParam(required = false) String operator,
                          @RequestParam(required = false) String action,
                          @RequestParam(required = false) String startDate,
                          @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();

        if (operator != null && !operator.isEmpty()) {
            wrapper.like(OperationLog::getOperator, operator);
        }
        if (action != null && !action.isEmpty()) {
            wrapper.eq(OperationLog::getAction, action);
        }
        if (startDate != null && !startDate.isEmpty()) {
            LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
            wrapper.ge(OperationLog::getCreateTime, start);
        }
        if (endDate != null && !endDate.isEmpty()) {
            LocalDateTime end = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
            wrapper.le(OperationLog::getCreateTime, end);
        }

        wrapper.orderByDesc(OperationLog::getCreateTime);
        List<OperationLog> logs = operationLogMapper.selectList(wrapper);
        return Result.success(logs);
    }

    // 添加操作日志（内部调用）
    public void addLog(String operator, String action, String target, String details, String ip) {
        OperationLog log = new OperationLog();
        log.setOperator(operator);
        log.setAction(action);
        log.setTarget(target);
        log.setDetails(details);
        log.setIp(ip);
        log.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(log);
    }
    @PostMapping("/add")
    public Result addLog(@RequestBody Map<String, String> logData) {
        OperationLog log = new OperationLog();
        log.setOperator(logData.get("operator"));
        log.setAction(logData.get("action"));
        log.setTarget(logData.get("target"));
        log.setDetails(logData.get("details"));
        log.setIp(logData.get("ip"));
        log.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(log);
        return Result.success(null);
    }
}
