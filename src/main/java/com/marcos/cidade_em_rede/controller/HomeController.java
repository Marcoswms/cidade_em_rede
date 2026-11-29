
package com.marcos.cidade_em_rede.controller;

import com.marcos.cidade_em_rede.dto.UsuarioResponseDTO;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String paginaInicial(HttpSession session) {

        UsuarioResponseDTO usuarioLogado =
                (UsuarioResponseDTO) session.getAttribute("usuarioLogado");

        if (usuarioLogado == null) {
            return "redirect:/login";
        }

        if (usuarioLogado.getPerfil().name().equals("FUNCIONARIO")) {
            return "redirect:/painel";
        }

        return "redirect:/web/ocorrencias";
    }
}