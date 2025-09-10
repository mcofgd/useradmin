package com.example.useradmin.controller;

import com.example.useradmin.entity.User;
import com.example.useradmin.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api/chart")
public class ChartController {

    @Autowired
    private UserRepository userRepository;

    // 模拟用户年龄分布
    @GetMapping("/age-distribution-mock")
    public Map<String, Object> getAgeDistributionMock() {
        Map<String, Object> result = new HashMap<>();
        result.put("labels", Arrays.asList("18-25", "26-35", "36-45", "46-60", "60+"));
        result.put("data", Arrays.asList(10, 20, 15, 5, 3));
        return result;
    }

    // 模拟用户角色分布
    @GetMapping("/role-distribution")
    public Map<String, Object> getRoleDistribution() {
        Map<String, Object> result = new HashMap<>();
        result.put("labels", Arrays.asList("管理员", "普通用户"));
        result.put("data", Arrays.asList(5, 25));
        return result;
    }

    // 用户籍贯分布
    @GetMapping("/address-distribution")
    public Map<String, Object> getAddressDistribution() {
        List<User> users = userRepository.findAll();
        Map<String, Integer> addressCount = new HashMap<>();
        for (User user : users) {
            String address = user.getAddress();
            addressCount.put(address, addressCount.getOrDefault(address, 0) + 1);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("labels", new ArrayList<>(addressCount.keySet()));
        result.put("data", new ArrayList<>(addressCount.values()));
        return result;
    }

    // 用户年龄层次分布
    @GetMapping("/age-distribution")
    public Map<String, Object> getAgeDistribution() {
        List<User> users = userRepository.findAll();
        Map<String, Integer> ageCount = new HashMap<>();
        for (User user : users) {
            int age = user.getAge();
            if (age >= 18 && age <= 25) {
                ageCount.put("18-25", ageCount.getOrDefault("18-25", 0) + 1);
            } else if (age >= 26 && age <= 35) {
                ageCount.put("26-35", ageCount.getOrDefault("26-35", 0) + 1);
            } else if (age >= 36 && age <= 45) {
                ageCount.put("36-45", ageCount.getOrDefault("36-45", 0) + 1);
            } else if (age >= 46 && age <= 60) {
                ageCount.put("46-60", ageCount.getOrDefault("46-60", 0) + 1);
            } else if (age > 60) {
                ageCount.put("60+", ageCount.getOrDefault("60+", 0) + 1);
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("labels", new ArrayList<>(ageCount.keySet()));
        result.put("data", new ArrayList<>(ageCount.values()));
        return result;
    }

    // 用户部门人数分布
    @GetMapping("/department-distribution")
    public Map<String, Object> getDepartmentDistribution() {
        List<User> users = userRepository.findAll();
        Map<String, Integer> departmentCount = new HashMap<>();
        for (User user : users) {
            String department = user.getDepartment();
            departmentCount.put(department, departmentCount.getOrDefault(department, 0) + 1);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("labels", new ArrayList<>(departmentCount.keySet()));
        result.put("data", new ArrayList<>(departmentCount.values()));
        return result;
    }

}