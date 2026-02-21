package com.lli;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LliApplication {
    public static void main(String[] args) {
        SpringApplication.run(LliApplication.class, args);
    }
}
