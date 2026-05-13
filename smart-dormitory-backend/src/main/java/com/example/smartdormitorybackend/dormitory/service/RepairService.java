package com.example.smartdormitorybackend.dormitory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.smartdormitorybackend.Entity.Repair;

import java.util.List;


public interface RepairService extends IService<Repair> {
    // 获取所有报修
    List<Repair> list();

    // 按状态筛选
    List<Repair> listByStatus(String status);

    // 派单
    boolean assign(Long id, String worker, String workerPhone, String scheduledTime);

    // 完成报修
    boolean complete(Long id, String result);
    // 自定义方法
}
