package com.example.perf_homework;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class PerfHomeworkApplication {

    public static void main(String[] args) {
        SpringApplication.run(PerfHomeworkApplication.class, args);
    }
}