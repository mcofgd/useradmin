package com.example.useradmin.config;

import com.example.useradmin.entity.User;
import com.example.useradmin.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        // 检查是否已有管理员用户
        if (userRepository.findByUsername("admin").isEmpty()) {
            // 创建默认管理员用户
            User admin = new User();
            admin.setEmployeeId("ADMIN001");
            admin.setUsername("admin");
            admin.setPassword("123456");
            admin.setRole("admin");
            admin.setEmail("admin@example.com");
            admin.setAge(30);
            admin.setDepartment("管理部");
            admin.setLink("13800000000");
            admin.setAddress("北京");
            admin.setBirthday(LocalDate.of(1990, 1, 1));
            
            userRepository.save(admin);
            System.out.println("默认管理员用户已创建: admin/123456");
        }

        // 检查是否已有普通用户
        if (userRepository.findByUsername("user1").isEmpty()) {
            // 创建默认普通用户
            User user = new User();
            user.setEmployeeId("USER001");
            user.setUsername("user1");
            user.setPassword("123456");
            user.setRole("user");
            user.setEmail("user1@example.com");
            user.setAge(25);
            user.setDepartment("研发部");
            user.setLink("13800000001");
            user.setAddress("上海");
            user.setBirthday(LocalDate.of(1995, 5, 15));
            
            userRepository.save(user);
            System.out.println("默认普通用户已创建: user1/123456");
        }
    }
}



