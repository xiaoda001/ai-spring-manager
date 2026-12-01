package com.aispringmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AiSpringManagerApplication {

    // 从这个包开始扫描组件，因此 controller、service 等子包都会被 Spring 发现。
    public static void main(String[] args) {
        SpringApplication.run(AiSpringManagerApplication.class, args);
    }
}
