package com.portfolio.fundoffice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class FundOfficeApplication {
    public static void main(String[] args) {
        SpringApplication.run(FundOfficeApplication.class, args);
    }
}
