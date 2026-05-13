package com.example.smartdormitorybackend.dormitory.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.smartdormitorybackend.Entity.Dormitory;
import com.example.smartdormitorybackend.dormitory.mapper.DormitoryMapper;
import com.example.smartdormitorybackend.dormitory.service.DormitoryService;
import org.springframework.stereotype.Service;

@Service
public class DormitoryServiceImpl extends ServiceImpl<DormitoryMapper, Dormitory> implements DormitoryService {
}
