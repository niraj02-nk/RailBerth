package com.niraj.railberth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class RailBerthApplication {
    public static void main(String[] args) {
        SpringApplication.run(RailBerthApplication.class, args);
    }
}