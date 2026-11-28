package com.marcos.cidade_em_rede.controller;

import com.marcos.cidade_em_rede.dto.UsuarioCadastroDTO;
import com.marcos.cidade_em_rede.dto.UsuarioLoginDTO;
import com.marcos.cidade_em_rede.dto.UsuarioResponseDTO;
import com.marcos.cidade_em_rede.entity.Usuario;
import com.marcos.cidade_em_rede.service.UsuarioService;
import com.marcos.cidade_em_rede.repository.UsuarioRepository;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final AuthenticationManager authenticationManager;

    private final HttpSessionSecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public UsuarioController(
            UsuarioService usuarioService,
            UsuarioRepository usuarioRepository,
            AuthenticationManager authenticationManager) {

        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> cadastrar(
            @Valid @RequestBody UsuarioCadastroDTO dto) {

        Usuario usuario = usuarioService.cadastrar(dto);

        UsuarioResponseDTO resposta = new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                usuario.isAtivo(),
                usuario.getDataCadastro()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody UsuarioLoginDTO dto,
            HttpServletRequest request,
            HttpServletResponse response) {

        String email = dto.getEmail().trim().toLowerCase(Locale.ROOT);

        try {

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            dto.getSenha()
                    )
            );

            SecurityContext contexto = SecurityContextHolder.createEmptyContext();
            contexto.setAuthentication(authentication);
            SecurityContextHolder.setContext(contexto);

            securityContextRepository.saveContext(
                    contexto,
                    request,
                    response
            );

            Usuario usuario = usuarioRepository.findByEmail(email)
                    .orElseThrow();

            UsuarioResponseDTO resposta = new UsuarioResponseDTO(
                    usuario.getId(),
                    usuario.getNome(),
                    usuario.getEmail(),
                    usuario.getPerfil(),
                    usuario.isAtivo(),
                    usuario.getDataCadastro()
            );

            return ResponseEntity.ok(resposta);

        } catch (AuthenticationException exception) {

            SecurityContextHolder.clearContext();

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "erro",
                            "E-mail ou senha inválidos."
                    ));
        }
    }
}