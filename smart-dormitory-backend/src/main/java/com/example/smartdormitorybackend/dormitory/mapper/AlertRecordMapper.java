package com.example.smartdormitorybackend.dormitory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.smartdormitorybackend.Entity.AlertRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AlertRecordMapper extends BaseMapper<AlertRecord> {

    @Select("SELECT COUNT(*) FROM alert_record WHERE alert_date = #{date}")
    int countByDate(String date);
}
