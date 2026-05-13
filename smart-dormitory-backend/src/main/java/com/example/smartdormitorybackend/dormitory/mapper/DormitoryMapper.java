package com.example.smartdormitorybackend.dormitory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.smartdormitorybackend.Entity.Dormitory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DormitoryMapper extends BaseMapper<Dormitory> {

    // 根据宿舍号查询（如 "A栋101"）
    @Select("SELECT * FROM dormitory WHERE CONCAT(building, room) = #{dormId}")
    Dormitory findByDormId(String dormId);
}
