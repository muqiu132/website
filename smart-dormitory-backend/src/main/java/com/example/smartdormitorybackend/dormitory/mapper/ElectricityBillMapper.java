package com.example.smartdormitorybackend.dormitory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.smartdormitorybackend.Entity.ElectricityBill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ElectricityBillMapper extends BaseMapper<ElectricityBill> {

    @Select("SELECT * FROM electricity_bill WHERE dormitory_no = #{dormitoryNo} ORDER BY year DESC, month DESC")
    List<ElectricityBill> getByDormitory(String dormitoryNo);
}
