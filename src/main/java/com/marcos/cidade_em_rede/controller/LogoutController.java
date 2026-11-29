
package com.marcos.cidade_em_rede.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LogoutController {

    @GetMapping("/logout")
    public String realizarLogout(HttpSession session) {

        SecurityContextHolder.clearContext();

        session.invalidate();

        return "redirect:/login";
    }
}