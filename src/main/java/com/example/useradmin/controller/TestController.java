package com.example.useradmin.controller;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 * 用于验证API是否正常工作
 */
@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*")
public class TestController {

    /**
     * 简单的测试接口
     */
    @GetMapping("/hello")
    public Map<String, Object> hello() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "API测试成功");
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    /**
     * 测试同步接口
     */
    @PostMapping("/sync")
    public Map<String, Object> testSync() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "同步测试成功");
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}




