package com.example.useradmin.service;

import com.example.useradmin.entity.User;
import com.example.useradmin.repository.UserRepository;
import com.example.useradmin.repository.AttendanceRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private DataSyncService dataSyncService;

    @Autowired
    private AttendanceRepository attendanceRepository;

    public Optional<User> login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        return userOpt.filter(user -> user.getPassword().equals(password));
    }

    public String addUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            return "用户名已存在";
        }
        userRepository.save(user);
        return "新增成功";
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void deleteUser(Long id) {
        userRepository.findById(id).ifPresent(user -> {
            // 先删除该用户的考勤记录
            if (user.getEmployeeId() != null) {
                attendanceRepository.deleteByEmployeeId(user.getEmployeeId());
            }
            if (user.getUsername() != null) {
                attendanceRepository.deleteByUsername(user.getUsername());
            }
            userRepository.deleteById(id);
        });
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional
    public void updateUser(User user) {
        userRepository.findById(user.getId()).ifPresent(existing -> {
            boolean usernameChanged = existing.getUsername() != null && user.getUsername() != null && !existing.getUsername().equals(user.getUsername());
            boolean employeeIdChanged = existing.getEmployeeId() != null && user.getEmployeeId() != null && !existing.getEmployeeId().equals(user.getEmployeeId());

            // 批量更新考勤关联字段，而不是删除
            if (usernameChanged) {
                attendanceRepository.updateUsernameForUser(existing.getUsername(), user.getUsername());
            }
            if (employeeIdChanged) {
                attendanceRepository.updateEmployeeIdForUser(existing.getEmployeeId(), user.getEmployeeId());
            }

            userRepository.save(user);
        });
    }

    /**
     * 同步数据库 - 清空数据库后导入界面数据
     */
    public void syncDatabaseFromInterface() {
        // 调用数据同步服务
        dataSyncService.syncFromInterfaceData();
    }
}
