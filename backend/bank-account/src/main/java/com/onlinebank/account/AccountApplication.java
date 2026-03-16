package com.onlinebank.account;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.onlinebank")
@MapperScan(value = {"com.onlinebank.account.mapper", "com.onlinebank.common"}, annotationClass = org.apache.ibatis.annotations.Mapper.class)
@EnableScheduling
@EnableFeignClients(basePackages = "com.onlinebank.account.client")
public class AccountApplication {
    public static void main(String[] args) {
        SpringApplication.run(AccountApplication.class, args);
    }
}
