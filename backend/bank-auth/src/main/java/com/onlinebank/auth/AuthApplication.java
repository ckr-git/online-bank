package com.onlinebank.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.onlinebank")
@MapperScan(value = {"com.onlinebank.auth.mapper", "com.onlinebank.common"}, annotationClass = org.apache.ibatis.annotations.Mapper.class)
public class AuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}
