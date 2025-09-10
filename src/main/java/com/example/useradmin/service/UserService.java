package com.example.useradmin.service;

import com.example.useradmin.entity.User;
import com.example.useradmin.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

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

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public void updateUser(User user) {
        userRepository.save(user);
    }

    public void clearAllUsers() {
        userRepository.deleteAll();
    }
}
