package com.example.smartdormitorybackend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.smartdormitorybackend.dormitory.mapper")
public class SmartDormitoryBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartDormitoryBackendApplication.class, args);
    }

}