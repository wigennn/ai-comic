package com.ai.comic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class AiComicApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiComicApplication.class, args);
    }
}
