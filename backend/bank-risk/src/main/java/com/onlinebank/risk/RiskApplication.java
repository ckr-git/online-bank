package com.onlinebank.risk;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.onlinebank")
@MapperScan(value = {"com.onlinebank.risk.mapper", "com.onlinebank.common"}, annotationClass = org.apache.ibatis.annotations.Mapper.class)
public class RiskApplication {
    public static void main(String[] args) {
        SpringApplication.run(RiskApplication.class, args);
    }
}
