package com.example.useradmin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageRedirectController {
    @GetMapping("/")
    public String index() {
        return "redirect:/login.html"; // 重定向到静态资源
    }

    @GetMapping("/login")
    public String loginPage() {
        return "redirect:/login.html";
    }
}