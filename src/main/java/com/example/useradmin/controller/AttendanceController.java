package com.example.useradmin.controller;

import com.example.useradmin.entity.Attendance;
import com.example.useradmin.service.AttendanceService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    // 检查管理员权限
    private boolean isAdmin(HttpSession session) {
        Object user = session.getAttribute("user");
        if (user instanceof com.example.useradmin.entity.User) {
            return "admin".equals(((com.example.useradmin.entity.User) user).getRole()) || 
                   "管理员".equals(((com.example.useradmin.entity.User) user).getRole());
        }
        return false;
    }

    // 获取所有考勤记录
    @GetMapping
    public ResponseEntity<List<Attendance>> getAllAttendance(HttpSession session) {
        // 暂时移除权限检查，允许所有访问
        // if (!isAdmin(session)) {
        //     return ResponseEntity.status(403).build();
        // }
        List<Attendance> attendanceList = attendanceService.getAllAttendance();
        return ResponseEntity.ok(attendanceList);
    }

    // 根据ID获取考勤记录
    @GetMapping("/{id}")
    public ResponseEntity<Attendance> getAttendanceById(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(403).build();
        }
        Optional<Attendance> attendance = attendanceService.getAttendanceById(id);
        return attendance.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // 添加考勤记录
    @PostMapping
    public ResponseEntity<Map<String, Object>> addAttendance(@RequestBody Attendance attendance, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        // 暂时移除权限检查，允许所有访问
        // if (!isAdmin(session)) {
        //     result.put("status", "error");
        //     result.put("message", "权限不足，只有管理员可以添加考勤记录");
        //     return ResponseEntity.status(403).body(result);
        // }

        try {
            Attendance savedAttendance = attendanceService.addAttendance(attendance);
            result.put("status", "success");
            result.put("message", "考勤记录添加成功");
            result.put("data", savedAttendance);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    // 更新考勤记录
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateAttendance(@PathVariable Long id, 
                                                              @RequestBody Attendance attendance, 
                                                              HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        // 暂时移除权限检查，允许所有访问
        // if (!isAdmin(session)) {
        //     result.put("status", "error");
        //     result.put("message", "权限不足，只有管理员可以修改考勤记录");
        //     return ResponseEntity.status(403).body(result);
        // }

        try {
            attendance.setId(id);
            Attendance updatedAttendance = attendanceService.updateAttendance(attendance);
            result.put("status", "success");
            result.put("message", "考勤记录更新成功");
            result.put("data", updatedAttendance);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    // 删除考勤记录
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteAttendance(@PathVariable Long id, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        // 暂时移除权限检查，允许所有访问
        // if (!isAdmin(session)) {
        //     result.put("status", "error");
        //     result.put("message", "权限不足，只有管理员可以删除考勤记录");
        //     return ResponseEntity.status(403).body(result);
        // }

        try {
            attendanceService.deleteAttendance(id);
            result.put("status", "success");
            result.put("message", "考勤记录删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    // 搜索考勤记录
    @GetMapping("/search")
    public ResponseEntity<List<Attendance>> searchAttendance(
            @RequestParam(required = false) String employeeId,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpSession session) {
        
        // 暂时移除权限检查，允许所有访问
        // if (!isAdmin(session)) {
        //     return ResponseEntity.status(403).build();
        // }
        
        List<Attendance> attendanceList = attendanceService.searchAttendance(employeeId, username, status, startDate, endDate);
        return ResponseEntity.ok(attendanceList);
    }

    // 根据员工号查询考勤记录
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<Attendance>> getAttendanceByEmployeeId(@PathVariable String employeeId, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(403).build();
        }
        List<Attendance> attendanceList = attendanceService.getAttendanceByEmployeeId(employeeId);
        return ResponseEntity.ok(attendanceList);
    }

    // 根据用户名查询考勤记录
    @GetMapping("/user/{username}")
    public ResponseEntity<List<Attendance>> getAttendanceByUsername(@PathVariable String username, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(403).build();
        }
        List<Attendance> attendanceList = attendanceService.getAttendanceByUsername(username);
        return ResponseEntity.ok(attendanceList);
    }

    // 根据日期范围查询考勤记录
    @GetMapping("/date-range")
    public ResponseEntity<List<Attendance>> getAttendanceByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpSession session) {
        
        // 暂时移除权限检查，允许所有访问
        // if (!isAdmin(session)) {
        //     return ResponseEntity.status(403).build();
        // }
        
        List<Attendance> attendanceList = attendanceService.getAttendanceByDateRange(startDate, endDate);
        return ResponseEntity.ok(attendanceList);
    }

    // 获取考勤统计信息
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Long>> getAttendanceStatistics(
            @RequestParam(required = false) String employeeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpSession session) {
        
        if (!isAdmin(session)) {
            return ResponseEntity.status(403).build();
        }
        
        Map<String, Long> statistics;
        if (employeeId != null && !employeeId.trim().isEmpty()) {
            statistics = attendanceService.getAttendanceStatistics(employeeId, startDate, endDate);
        } else {
            statistics = attendanceService.getGlobalAttendanceStatistics(startDate, endDate);
        }
        
        return ResponseEntity.ok(statistics);
    }

    // 生成模拟考勤数据
    @PostMapping("/generate-mock-data")
    public ResponseEntity<Map<String, Object>> generateMockData(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        // 暂时移除权限检查，允许所有访问
        // if (!isAdmin(session)) {
        //     result.put("status", "error");
        //     result.put("message", "权限不足，只有管理员可以生成模拟数据");
        //     return ResponseEntity.status(403).body(result);
        // }

        try {
            attendanceService.generateMockAttendanceData();
            result.put("status", "success");
            result.put("message", "模拟考勤数据生成成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "生成模拟数据失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    // 批量删除考勤记录
    @DeleteMapping("/batch")
    public ResponseEntity<Map<String, Object>> batchDeleteAttendance(@RequestBody List<Long> ids, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        // 暂时移除权限检查，允许所有访问
        // if (!isAdmin(session)) {
        //     result.put("status", "error");
        //     result.put("message", "权限不足，只有管理员可以批量删除考勤记录");
        //     return ResponseEntity.status(403).body(result);
        // }

        try {
            int deletedCount = 0;
            for (Long id : ids) {
                try {
                    attendanceService.deleteAttendance(id);
                    deletedCount++;
                } catch (Exception e) {
                    // 记录错误但继续删除其他记录
                    System.err.println("删除考勤记录失败，ID: " + id + ", 错误: " + e.getMessage());
                }
            }
            
            result.put("status", "success");
            result.put("message", "批量删除完成，成功删除 " + deletedCount + " 条记录");
            result.put("deletedCount", deletedCount);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "批量删除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}
