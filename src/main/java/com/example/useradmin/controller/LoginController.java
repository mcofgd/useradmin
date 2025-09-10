package com.example.useradmin.controller;

import com.example.useradmin.entity.User;
import com.example.useradmin.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;

@Controller
public class LoginController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ModelAndView login(@RequestParam String username,
                              @RequestParam String password,
                              HttpSession session) {
        Optional<User> userOpt = userService.login(username, password);
        if (userOpt.isPresent()) {
            session.setAttribute("user", userOpt.get());
            // 登录成功，跳转到 main.html
            return new ModelAndView("redirect:/web/main.html");
        } else {
            // 登录失败，返回 login.html，提示信息
            ModelAndView mv = new ModelAndView("redirect:/login.html");
            mv.addObject("error", "用户名或密码错误");
            return mv;
        }
    }
}