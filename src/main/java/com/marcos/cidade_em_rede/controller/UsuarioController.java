package com.marcos.cidade_em_rede.controller;

import com.marcos.cidade_em_rede.dto.UsuarioCadastroDTO;
import com.marcos.cidade_em_rede.dto.UsuarioResponseDTO;
import com.marcos.cidade_em_rede.entity.Usuario;
import com.marcos.cidade_em_rede.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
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
}