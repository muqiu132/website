package com.example.smartdormitorybackend.controller;

import com.example.smartdormitorybackend.Entity.DeviceLibrary;
import com.example.smartdormitorybackend.dormitory.mapper.DeviceLibraryMapper;
import com.example.smartdormitorybackend.dormitory.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/device-library")
@CrossOrigin(origins = "http://106.12.190.147:8888", allowCredentials = "true")
public class DeviceLibraryController {

    @Autowired
    private DeviceLibraryMapper deviceLibraryMapper;

    // 获取所有设备
    @GetMapping
    public Result getDevices() {
        List<DeviceLibrary> devices = deviceLibraryMapper.selectList(null);
        return Result.success(devices);
    }

    // 添加设备
    @PostMapping
    public Result addDevice(@RequestBody DeviceLibrary device) {
        device.setAddTime(LocalDateTime.now());
        device.setCreateTime(LocalDateTime.now());
        deviceLibraryMapper.insert(device);
        return Result.success(device);
    }

    // 删除设备
    @DeleteMapping("/{id}")
    public Result deleteDevice(@PathVariable Long id) {
        deviceLibraryMapper.deleteById(id);
        return Result.success(null);
    }
}
