package com.training.gym;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.training.gym", "com.epam.training.security"})
public class GymCrmApp {

    public static void main(String[] args) {
        SpringApplication.run(GymCrmApp.class, args);
    }
}