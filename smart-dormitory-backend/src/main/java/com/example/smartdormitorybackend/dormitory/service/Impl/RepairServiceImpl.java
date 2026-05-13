package com.example.smartdormitorybackend.dormitory.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.smartdormitorybackend.Entity.Repair;
import com.example.smartdormitorybackend.dormitory.mapper.RepairMapper;
import com.example.smartdormitorybackend.dormitory.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RepairServiceImpl extends ServiceImpl<RepairMapper, Repair> implements RepairService {

    @Autowired
    private RepairMapper repairMapper;

    @Override
    public List<Repair> list() {
        return lambdaQuery()
                .orderByDesc(Repair::getCreateTime)
                .list();
    }

    @Override
    public List<Repair> listByStatus(String status) {
        return lambdaQuery()
                .eq(Repair::getStatus, status)
                .orderByDesc(Repair::getCreateTime)
                .list();
    }

    @Override
    @Transactional
    public boolean assign(Long id, String worker, String workerPhone, String scheduledTime) {
        // 方法1：使用 LambdaUpdateWrapper
        return lambdaUpdate()
                .eq(Repair::getId, id)
                .set(Repair::getStatus, "assigned")  // 已派单状态
                .set(Repair::getWorker, worker)
                .set(Repair::getWorkerPhone, workerPhone)
                .set(Repair::getScheduledTime, scheduledTime)
                .set(Repair::getAssignTime, LocalDateTime.now())
                .update();

    }

    @Override
    @Transactional
    public boolean complete(Long id, String result) {
         //方法1：使用 LambdaUpdateWrapper
        return lambdaUpdate()
                .eq(Repair::getId, id)
                .set(Repair::getStatus, "completed")  // 已完成状态
                .set(Repair::getResult, result)
                .set(Repair::getCompleteTime, LocalDateTime.now())
                .update();
    }
}
