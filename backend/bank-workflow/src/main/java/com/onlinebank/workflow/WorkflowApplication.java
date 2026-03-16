package com.onlinebank.workflow;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.onlinebank")
@MapperScan(value = {"com.onlinebank.workflow.mapper", "com.onlinebank.common"}, annotationClass = org.apache.ibatis.annotations.Mapper.class)
@EnableScheduling
public class WorkflowApplication {
    public static void main(String[] args) {
        SpringApplication.run(WorkflowApplication.class, args);
    }
}
