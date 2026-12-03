package com.deloitte.benchmatcher;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class BenchMatcherApplication {

    public static void main(String[] args) {
        SpringApplication.run(BenchMatcherApplication.class, args);
    }
}