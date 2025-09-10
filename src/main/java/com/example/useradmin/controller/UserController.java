package com.example.useradmin.controller;

import com.example.useradmin.entity.User;
import com.example.useradmin.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    // 登录接口
    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username,
                                     @RequestParam String password,
                                     HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        Optional<User> userOpt = userService.login(username, password);
        if (userOpt.isPresent()) {
            session.setAttribute("user", userOpt.get());
            result.put("status", "success");
            result.put("role", userOpt.get().getRole());
        } else {
            result.put("status", "fail");
            result.put("msg", "用户名或密码错误");
        }
        return result;
    }

    // 登出接口
    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        return Map.of("status", "success");
    }

    // 查询所有用户
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userService.findAllUsers();
    }

    // 添加用户
    @PostMapping("/users")
    public Map<String, String> addUser(@RequestBody User user) {
        String msg = userService.addUser(user);
        return Map.of("msg", msg);
    }

    // 删除用户
    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    // 根据 ID 获取用户
    @GetMapping("/users/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.getUserById(id).orElse(null);
    }

    // 更新用户
    @PutMapping("/users")
    public void updateUser(@RequestBody User user) {
        userService.updateUser(user);
    }

    // 同步数据库 - 清空数据库后导入界面数据
    @PostMapping("/sync-database")
    public Map<String, Object> syncDatabase() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 调用数据同步服务，清空数据库并导入界面数据
            userService.syncDatabaseFromInterface();
            result.put("success", true);
            result.put("message", "数据库同步成功 - 已清空数据库并导入界面数据");
            result.put("timestamp", System.currentTimeMillis());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "数据库同步失败: " + e.getMessage());
            result.put("timestamp", System.currentTimeMillis());
        }
        return result;
    }

    // 获取数据统计 - 临时解决方案
    @GetMapping("/data-statistics")
    public Map<String, Object> getDataStatistics() {
        Map<String, Object> result = new HashMap<>();
        try {
            long userCount = userService.findAllUsers().size();
            result.put("success", true);
            result.put("data", String.format("📊 数据统计:\n用户数量: %d\n最后同步时间: %s", 
                userCount, java.time.LocalDate.now()));
            result.put("timestamp", System.currentTimeMillis());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取统计信息失败: " + e.getMessage());
            result.put("timestamp", System.currentTimeMillis());
        }
        return result;
    }
}