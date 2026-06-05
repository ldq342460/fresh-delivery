package com.fresh.delivery;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.fresh.delivery.mapper")
@EnableScheduling
public class FreshDeliveryApplication {
    public static void main(String[] args) {
        SpringApplication.run(FreshDeliveryApplication.class, args);
    }
}
