
package com.marcos.cidade_em_rede.service;

import com.marcos.cidade_em_rede.dto.UsuarioCadastroDTO;
import com.marcos.cidade_em_rede.entity.Usuario;
import com.marcos.cidade_em_rede.enums.PerfilUsuario;
import com.marcos.cidade_em_rede.exception.EmailJaCadastradoException;
import com.marcos.cidade_em_rede.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailExiste(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    public Usuario cadastrar(UsuarioCadastroDTO dto) {
        String email = dto.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (emailExiste(email)) {
            throw new EmailJaCadastradoException("Este e-mail já está cadastrado.");
        }
        Usuario usuario = new Usuario();

        usuario.setNome(dto.getNome().trim());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        usuario.setPerfil(PerfilUsuario.CIDADAO);
        usuario.setAtivo(true);

        return usuarioRepository.save(usuario);
    }
}
