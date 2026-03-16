package com.onlinebank.ledger;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.onlinebank")
@MapperScan({"com.onlinebank.ledger.mapper", "com.onlinebank.ledger.reconciliation.mapper", "com.onlinebank.common"})
public class LedgerApplication {
    public static void main(String[] args) {
        SpringApplication.run(LedgerApplication.class, args);
    }
}
