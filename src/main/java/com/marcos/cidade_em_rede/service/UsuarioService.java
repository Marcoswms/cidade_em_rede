package com.marcos.cidade_em_rede.service;

import com.marcos.cidade_em_rede.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public boolean emailExiste(String email) {
        return usuarioRepository.existsByEmail(email);
    }
}