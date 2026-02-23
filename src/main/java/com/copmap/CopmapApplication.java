package com.copmap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class CopmapApplication {
    public static void main(String[] args) {
        SpringApplication.run(CopmapApplication.class, args);
    }
}
