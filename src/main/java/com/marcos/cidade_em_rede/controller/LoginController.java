package com.marcos.cidade_em_rede.controller;

import com.marcos.cidade_em_rede.dto.UsuarioLoginDTO;
import com.marcos.cidade_em_rede.dto.UsuarioResponseDTO;
import com.marcos.cidade_em_rede.entity.Usuario;
import com.marcos.cidade_em_rede.repository.UsuarioRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Locale;

@Controller
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;

    private final HttpSessionSecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public LoginController(
            AuthenticationManager authenticationManager,
            UsuarioRepository usuarioRepository) {

        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/login")
    public String exibirLogin(Model model) {

        model.addAttribute("loginForm", new UsuarioLoginDTO());

        return "usuario/login";
    }

    @PostMapping("/login")
    public String realizarLogin(
            @Valid @ModelAttribute("loginForm") UsuarioLoginDTO form,
            BindingResult resultado,
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session,
            Model model) {

        if (resultado.hasErrors()) {
            return "usuario/login";
        }

        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);

        try {

            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    form.getSenha()
                            )
                    );

            SecurityContext contexto =
                    SecurityContextHolder.createEmptyContext();

            contexto.setAuthentication(authentication);

            SecurityContextHolder.setContext(contexto);

            securityContextRepository.saveContext(
                    contexto,
                    request,
                    response
            );

            Usuario usuario = usuarioRepository.findByEmail(email)
                    .orElseThrow();

            UsuarioResponseDTO usuarioLogado = new UsuarioResponseDTO(
                    usuario.getId(),
                    usuario.getNome(),
                    usuario.getEmail(),
                    usuario.getPerfil(),
                    usuario.isAtivo(),
                    usuario.getDataCadastro()
            );

            session.setAttribute("usuarioLogado", usuarioLogado);

            // Redireciona de acordo com o perfil do usuário.
            if (usuario.getPerfil().name().equals("FUNCIONARIO")) {
                return "redirect:/painel";
            }

            return "redirect:/web/ocorrencias";

        } catch (AuthenticationException exception) {

            SecurityContextHolder.clearContext();

            model.addAttribute(
                    "erro",
                    "E-mail ou senha inválidos."
            );

            model.addAttribute("loginForm", form);

            return "usuario/login";
        }
    }
}