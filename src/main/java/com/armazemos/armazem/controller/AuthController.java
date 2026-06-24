package com.armazemos.armazem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String login(
            @RequestParam(required = false) Boolean error,
            @RequestParam(required = false) Boolean logout,
            Model model) {
        if (Boolean.TRUE.equals(error))  model.addAttribute("erro",   "E-mail ou senha incorretos.");
        if (Boolean.TRUE.equals(logout)) model.addAttribute("logout", "Você saiu do sistema.");
        return "auth/login";
    }
}
