package com.training.gym;

import com.training.gym.feign.TrainerWorkloadClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.training.gym", "com.epam.training.security"})
@EnableFeignClients(clients = TrainerWorkloadClient.class)
public class GymCrmApp {

    public static void main(String[] args) {
        SpringApplication.run(GymCrmApp.class, args);
    }
}