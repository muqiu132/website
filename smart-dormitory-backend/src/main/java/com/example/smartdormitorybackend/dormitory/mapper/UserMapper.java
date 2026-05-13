package com.example.smartdormitorybackend.dormitory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.smartdormitorybackend.Entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);
    // 查询有学生的宿舍（dorm_id 不为空的宿舍）
    @Select("SELECT DISTINCT dorm_id FROM user WHERE dorm_id IS NOT NULL AND dorm_id != ''")
    List<String> selectOccupiedDorms();
}
