package com.example.smartdormitorybackend.controller;

import com.example.smartdormitorybackend.Entity.Repair;
import com.example.smartdormitorybackend.dormitory.dTO.AssignDTO;
import com.example.smartdormitorybackend.dormitory.dTO.CompleteDTO;
import com.example.smartdormitorybackend.dormitory.utils.Result;
import com.example.smartdormitorybackend.dormitory.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/repairs")
@CrossOrigin(origins = "http://106.12.190.147:8888", allowCredentials = "true")
public class RepairController {

    @Autowired
    private RepairService repairService;

    // 获取所有报修
    @GetMapping
    public Result list() {
        return Result.success(repairService.list());
    }

    // 按状态筛选
    @GetMapping("/status/{status}")
    public Result listByStatus(@PathVariable String status) {
        return Result.success(repairService.listByStatus(status));
    }

    // 登录接口
    @PostMapping("/auth/login")
    public Result login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");
        String dormId = loginData.get("dorm_id");

        // 简单的测试验证（正式项目需要查数据库）
        if ("2023001".equals(username) && "123456".equals(password)) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("username", username);
            userInfo.put("role", "student");
            userInfo.put("dorm_id", dormId);
            return Result.success(userInfo);
        }

        if ("admin".equals(username) && "123456".equals(password)) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("username", username);
            userInfo.put("role", "admin");
            return Result.success(userInfo);
        }

        return Result.error("用户名或密码错误");
    }
    // 提交报修
    @PostMapping
    public Result add(@RequestBody Repair repair) {
        repair.setStatus("pending");
        repair.setCreateTime(LocalDateTime.now());
        repairService.save(repair);
        return Result.success(repair);
    }

    // 派单
    @PutMapping("/{id}/assign")
    public Result assign(@PathVariable Long id, @RequestBody AssignDTO assignDTO) {
        boolean success = repairService.assign(id, assignDTO.getWorker(),
                assignDTO.getWorkerPhone(), assignDTO.getScheduledTime());
        if (success) {
            return Result.success(null);
        }
        return Result.error("派单失败，维修人员不可用");
    }

    // 完成报修
    @PutMapping("/{id}/complete")
    public Result complete(@PathVariable Long id, @RequestBody CompleteDTO completeDTO) {
        boolean success = repairService.complete(id, completeDTO.getResult());
        if (success) {
            return Result.success(null);
        }
        return Result.error("完成失败");
    }
    // 获取报修统计数据
    @GetMapping("/statistics")
    public Result getRepairStatistics() {
        // 待处理数量 - 将 Long 转换为 int
        Long pendingLong = repairService.lambdaQuery().eq(Repair::getStatus, "pending").count();
        int pending = pendingLong.intValue();

        // 按类型统计
        Long circuitLong = repairService.lambdaQuery().eq(Repair::getType, "circuit").count();
        int circuit = circuitLong.intValue();

        Long meterLong = repairService.lambdaQuery().eq(Repair::getType, "meter").count();
        int meter = meterLong.intValue();

        Long socketLong = repairService.lambdaQuery().eq(Repair::getType, "socket").count();
        int socket = socketLong.intValue();

        Map<String, Object> stats = new HashMap<>();
        stats.put("pending", pending);
        stats.put("circuit", circuit);
        stats.put("meter", meter);
        stats.put("socket", socket);

        return Result.success(stats);
    }
}
