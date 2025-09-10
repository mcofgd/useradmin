package com.example.useradmin.controller;

import com.example.useradmin.service.DataSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据同步控制器
 * 提供数据同步相关的API接口
 */
@RestController
@RequestMapping("/api/sync")
public class DataSyncController {

    @Autowired
    private DataSyncService dataSyncService;

    /**
     * 手动触发数据同步 - 清空数据库后导入界面数据
     */
    @PostMapping("/trigger")
    public ResponseEntity<Map<String, Object>> triggerSync() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            dataSyncService.syncData();
            response.put("success", true);
            response.put("message", "数据同步成功 - 已清空数据库并导入界面数据");
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "数据同步失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 从界面数据同步到数据库
     */
    @PostMapping("/sync-from-interface")
    public ResponseEntity<Map<String, Object>> syncFromInterface() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            dataSyncService.syncFromInterfaceData();
            response.put("success", true);
            response.put("message", "界面数据同步成功 - 已清空数据库并导入界面数据");
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "界面数据同步失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 获取数据统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String statistics = dataSyncService.getDataStatistics();
            response.put("success", true);
            response.put("data", statistics);
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取统计信息失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 检查数据同步状态
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getSyncStatus() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String statistics = dataSyncService.getDataStatistics();
            response.put("success", true);
            response.put("status", "ready");
            response.put("statistics", statistics);
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("status", "error");
            response.put("message", "检查状态失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 强制重新生成所有数据
     */
    @PostMapping("/force-regenerate")
    public ResponseEntity<Map<String, Object>> forceRegenerateData() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            dataSyncService.forceRegenerateData();
            response.put("success", true);
            response.put("message", "数据强制重新生成成功");
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "数据强制重新生成失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 验证数据一致性
     */
    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateData() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String validationReport = dataSyncService.validateDataConsistency();
            response.put("success", true);
            response.put("data", validationReport);
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "数据验证失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(500).body(response);
        }
    }
}
