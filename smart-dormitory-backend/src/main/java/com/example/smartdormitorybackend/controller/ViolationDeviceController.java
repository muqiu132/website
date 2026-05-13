package com.example.smartdormitorybackend.controller;

import com.example.smartdormitorybackend.Entity.ViolationDevice;
import com.example.smartdormitorybackend.dormitory.mapper.ViolationDeviceMapper;
import com.example.smartdormitorybackend.dormitory.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequestMapping("/api/violation-device")
@CrossOrigin(origins = "http://106.12.190.147:8888", allowCredentials = "true")
public class ViolationDeviceController {

    @Autowired
    private ViolationDeviceMapper violationDeviceMapper;

    // 获取所有违规电器
    @GetMapping
    public Result getViolationDevices() {
        List<ViolationDevice> devices = violationDeviceMapper.selectList(null);
        return Result.success(devices);
    }

    // 添加违规电器
    @PostMapping
    public Result addViolationDevice(@RequestBody ViolationDevice device) {
        device.setCreateTime(LocalDateTime.now());
        violationDeviceMapper.insert(device);
        return Result.success(device);
    }

    // 删除违规电器
    @DeleteMapping("/{id}")
    public Result deleteViolationDevice(@PathVariable Long id) {
        violationDeviceMapper.deleteById(id);
        return Result.success(null);
    }

}
