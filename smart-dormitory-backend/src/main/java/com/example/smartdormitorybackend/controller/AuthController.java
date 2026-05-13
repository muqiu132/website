package com.example.smartdormitorybackend.controller;

import com.example.smartdormitorybackend.Entity.User;
import com.example.smartdormitorybackend.dormitory.mapper.UserMapper;
import com.example.smartdormitorybackend.dormitory.dTO.AdminLoginDTO;
import com.example.smartdormitorybackend.dormitory.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://106.12.190.147:8888", allowCredentials = "true")
public class AuthController {

    @Autowired
    private UserMapper userMapper;

    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");
        String dormId = loginData.get("dorm_id");

        User user = userMapper.findByUsername(username);

        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!password.equals(user.getPassword())) {
            return Result.error("密码错误");
        }

        if ("student".equals(user.getRole())) {
            if (dormId == null || !dormId.equals(user.getDormId())) {
                return Result.error("宿舍号不正确");
            }
        }

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("name", user.getName());
        userInfo.put("role", user.getRole());
        userInfo.put("dorm_id", user.getDormId());

        return Result.success(userInfo);
    }

    @PostMapping("/admin/login")
    public Result adminLogin(@RequestBody AdminLoginDTO loginDTO) {
        if ("admin".equals(loginDTO.getUsername()) &&
                "123456".equals(loginDTO.getPassword())) {
            Map<String, Object> data = new HashMap<>();
            data.put("role", "admin");
            data.put("username", "admin");
            return Result.success(data);
        }
        return Result.error("账号或密码错误");
    }
}