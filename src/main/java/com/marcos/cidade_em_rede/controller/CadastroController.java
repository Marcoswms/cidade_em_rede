package com.marcos.cidade_em_rede.controller;

import com.marcos.cidade_em_rede.dto.UsuarioCadastroDTO;
import com.marcos.cidade_em_rede.exception.EmailJaCadastradoException;
import com.marcos.cidade_em_rede.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CadastroController {

    private final UsuarioService usuarioService;

    public CadastroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/cadastro")
    public String exibirCadastro(Model model) {

        model.addAttribute("usuarioForm", new UsuarioCadastroDTO());

        return "usuario/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrarUsuario(
            @Valid @ModelAttribute("usuarioForm") UsuarioCadastroDTO form,
            BindingResult resultado,
            @RequestParam("confirmacaoSenha") String confirmacaoSenha,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            return "usuario/cadastro";
        }

        if (!form.getSenha().equals(confirmacaoSenha)) {

            model.addAttribute("erro", "As senhas não coincidem.");

            return "usuario/cadastro";
        }

        try {

            usuarioService.cadastrar(form);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Cadastro realizado! Faça login para continuar."
            );

            return "redirect:/login";

        } catch (EmailJaCadastradoException exception) {

            model.addAttribute("erro", exception.getMessage());

            return "usuario/cadastro";
        }
    }
}