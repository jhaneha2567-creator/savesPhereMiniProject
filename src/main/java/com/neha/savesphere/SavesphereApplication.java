package com.neha.savesphere;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SavesphereApplication {
    public static void main(String[] args) {
        SpringApplication.run(SavesphereApplication.class, args);
    }
}
