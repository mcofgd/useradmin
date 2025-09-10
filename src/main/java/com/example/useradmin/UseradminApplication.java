package com.example.useradmin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling  // 启用定时任务
public class UseradminApplication {  // 类名保持不变
    public static void main(String[] args) {
        SpringApplication.run(UseradminApplication.class, args);
    }
}