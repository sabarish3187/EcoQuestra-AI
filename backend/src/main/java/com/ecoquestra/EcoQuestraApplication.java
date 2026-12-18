package com.ecoquestra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EcoQuestraApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcoQuestraApplication.class, args);
    }
}
