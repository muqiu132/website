package com.example.smartdormitorybackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.smartdormitorybackend.Entity.*;
import com.example.smartdormitorybackend.dormitory.mapper.*;
import com.example.smartdormitorybackend.dormitory.service.DormitoryService;
import com.example.smartdormitorybackend.dormitory.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dormitory")
@CrossOrigin(origins = "http://106.12.190.147:8888", allowCredentials = "true")
public class DormitoryController {

    @Autowired
    private DormitoryService dormitoryService;

    @Autowired
    private DormitoryMapper dormitoryMapper;

    @Autowired
    private WorkerMapper workerMapper;
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AlertRecordMapper alertRecordMapper;

    @Autowired
    private ElectricityBillMapper electricityBillMapper;

    // 获取所有宿舍
    @GetMapping
    public Result<List<Dormitory>> list() {
        return Result.success(dormitoryService.list());
    }

    // 按楼栋和楼层筛选
    @GetMapping("/filter")
    public Result<List<Dormitory>> filter(
            @RequestParam(required = false) String building,
            @RequestParam(required = false) Integer floor) {
        LambdaQueryWrapper<Dormitory> wrapper = new LambdaQueryWrapper<>();
        if (building != null) {
            wrapper.eq(Dormitory::getBuilding, building);
        }
        if (floor != null) {
            wrapper.eq(Dormitory::getFloor, floor);
        }
        return Result.success(dormitoryService.list(wrapper));
    }

    // 更新宿舍功率
    @PutMapping("/{id}/power")
    public Result<Void> updatePower(@PathVariable Long id, @RequestParam Integer power) {
        Dormitory dorm = dormitoryService.getById(id);
        if (dorm != null) {
            dorm.setPower(power);
            if (power > 2000) {
                dorm.setStatus("warning");
            }
            dormitoryService.updateById(dorm);
        }
        return Result.success(null);
    }

    // 获取宿舍用电信息（余额、当前功率）
    @GetMapping("/electricity")
    public Result getDormitoryElectricity(@RequestParam String dormId) {
        // 解码中文
        String decodedDormId = dormId;
        try {
            decodedDormId = URLDecoder.decode(dormId, "UTF-8");
        } catch (Exception e) {
            decodedDormId = dormId;
        }

        Dormitory dorm = dormitoryMapper.findByDormId(decodedDormId);

        if (dorm == null) {
            return Result.error("宿舍不存在: " + decodedDormId);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("balance", dorm.getBalance());
        data.put("power", dorm.getPower());
        data.put("status", dorm.getStatus());

        return Result.success(data);
    }
    // 充值接口
    @PostMapping("/recharge")
    public Result recharge(@RequestBody Map<String, Object> params) {
        String dormId = (String) params.get("dormId");
        BigDecimal amount = new BigDecimal(params.get("amount").toString());

        // 查询宿舍
        Dormitory dorm = dormitoryMapper.findByDormId(dormId);
        if (dorm == null) {
            return Result.error("宿舍不存在");
        }

        // 更新余额
        BigDecimal newBalance = dorm.getBalance().add(amount);
        dorm.setBalance(newBalance);
        dormitoryMapper.updateById(dorm);

        // 返回新余额
        Map<String, Object> data = new HashMap<>();
        data.put("balance", newBalance);
        data.put("message", "充值成功");

        return Result.success(data);
    }
    // 获取所有维修人员
    @GetMapping("/workers")
    public Result getWorkers() {
        List<Worker> workers = workerMapper.selectList(null);
        return Result.success(workers);
    }

    // 更新维修人员状态
    @PutMapping("/workers/{id}/status")
    public Result updateWorkerStatus(@PathVariable Long id, @RequestParam String status) {
        Worker worker = workerMapper.selectById(id);
        if (worker != null) {
            worker.setStatus(status);
            workerMapper.updateById(worker);
        }
        return Result.success(null);
    }
    // 获取宿舍统计信息
    @GetMapping("/statistics")
    public Result getStatistics() {
        // 宿舍总数
        int totalDorms = dormitoryMapper.selectCount(null).intValue();

        // 有学生的宿舍数
        List<String> occupiedDorms = userMapper.selectOccupiedDorms();
        int occupiedCount = occupiedDorms.size();

        // 入住率
        int occupancyRate = totalDorms == 0 ? 0 : (int) Math.round((double) occupiedCount / totalDorms * 100);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDorms", totalDorms);
        stats.put("occupiedCount", occupiedCount);
        stats.put("occupancyRate", occupancyRate);

        return Result.success(stats);
    }
    @GetMapping("/alerts/trend")
    public Result getAlertTrend() {
        List<Map<String, Object>> trend = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            String date = LocalDate.now().minusDays(i).toString();
            int count = alertRecordMapper.countByDate(date);

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date);
            dayData.put("count", count);
            trend.add(dayData);
        }

        return Result.success(trend);
    }

    @PostMapping("/alerts/record")
    public Result recordAlert(@RequestBody Map<String, Object> alertData) {
        AlertRecord record = new AlertRecord();
        record.setDormitory((String) alertData.get("dormitory"));
        record.setType((String) alertData.get("type"));
        record.setPower((Integer) alertData.get("power"));
        record.setAlertDate(LocalDate.parse((String) alertData.get("alertDate")));
        record.setCreateTime(LocalDateTime.now());

        alertRecordMapper.insert(record);
        return Result.success(null);
    }
    // 获取预警列表
    @GetMapping("/alerts")
    public Result getAlerts() {
        List<AlertRecord> alerts = alertRecordMapper.selectList(
                new LambdaQueryWrapper<AlertRecord>()
                        .orderByDesc(AlertRecord::getCreateTime)
                        .last("limit 10")
        );
        return Result.success(alerts);
    }


    // 处理预警（删除）
    @DeleteMapping("/alerts/{id}")
    public Result deleteAlert(@PathVariable Long id) {
        alertRecordMapper.deleteById(id);
        return Result.success(null);
    }

    // 批量处理预警
    @DeleteMapping("/alerts/batch")
    public Result batchDeleteAlerts() {
        alertRecordMapper.delete(null);
        return Result.success(null);
    }
    // 获取宿舍月度账单
    @GetMapping("/bills")
    public Result getBills(@RequestParam String dormitoryNo) {
        List<ElectricityBill> bills = electricityBillMapper.getByDormitory(dormitoryNo);
        return Result.success(bills);
    }
    // 获取宿舍成员（根据宿舍号查询学生）
    @GetMapping("/dorm/{dormNumber}/members")
    public Result getDormMembers(@PathVariable String dormNumber) {
        // 解码宿舍号（处理中文）
        String decodedDormNumber;
        try {
            decodedDormNumber = URLDecoder.decode(dormNumber, "UTF-8");
        } catch (Exception e) {
            decodedDormNumber = dormNumber;
        }

        // 查询该宿舍的所有学生（role = 'student' 且 dorm_id 匹配）
        List<User> members = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getDormId, decodedDormNumber)
                        .eq(User::getRole, "student")
        );

        return Result.success(members);
    }
}