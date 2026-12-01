package com.aispringmanager.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    // 只返回服务状态，不暴露数据库地址、密钥等环境信息。
    @GetMapping
    public HealthResponse getHealth() {
        return new HealthResponse("UP");
    }

    public record HealthResponse(String status) {
    }
}
