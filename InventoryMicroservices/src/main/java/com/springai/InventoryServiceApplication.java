package com.springai;

import org.springframework.boot.SpringApplication;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.cache.annotation.EnableCaching;

import lombok.extern.slf4j.Slf4j;

@SpringBootApplication
@EnableFeignClients
@EnableAsync
@EnableTransactionManagement
@EnableCaching
@Slf4j
public class InventoryServiceApplication {


    public static void main(String[] args) {
        log.info("Starting Inventory Service Application...");
        
        SpringApplication app = new SpringApplication(InventoryServiceApplication.class);
        
        // Set default profile if none specified
        if (System.getProperty("spring.profiles.active") == null) {
            app.setAdditionalProfiles("local");
        }
        
        app.run(args);
        
        log.info("Inventory Service Application started successfully!");
    }
}