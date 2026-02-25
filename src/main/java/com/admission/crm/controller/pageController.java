package com.admission.crm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class PageController {

    @GetMapping("/")
    public String home() {
        return "public/login";
    }

    @GetMapping("/home")
    public String homePage() {
        return "public/login";
    }

    @GetMapping("/about")
    public String about() {
        return "public/about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "public/contact";
    }

    @GetMapping("/register")
    public String register() {
        return "public/register";
    }

    @GetMapping("/login-form")
    public String loginForm() {
        return "public/login-form";
    }
}
