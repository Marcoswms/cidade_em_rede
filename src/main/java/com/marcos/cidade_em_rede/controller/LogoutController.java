package com.marcos.cidade_em_rede.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class LogoutController {

    @PostMapping("/logout")
    public String realizarLogout(HttpSession session) {

        SecurityContextHolder.clearContext();

        session.invalidate();

        return "redirect:/login";
    }
}