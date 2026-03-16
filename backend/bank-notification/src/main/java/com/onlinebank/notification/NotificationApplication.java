package com.onlinebank.notification;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.onlinebank")
@MapperScan(value = {"com.onlinebank.notification.mapper", "com.onlinebank.common"}, annotationClass = org.apache.ibatis.annotations.Mapper.class)
public class NotificationApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationApplication.class, args);
    }
}
