package com.armazemos.armazem.service;

import com.armazemos.armazem.dto.UsuarioDTO;
import com.armazemos.armazem.entity.Usuario;
import com.armazemos.armazem.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado: " + id));
    }

    @Transactional
    public Usuario salvar(UsuarioDTO dto) {
        // Validar e-mail único
        boolean emailExiste = dto.getId() == null
            ? usuarioRepository.existsByEmail(dto.getEmail())
            : usuarioRepository.existsByEmailAndIdNot(dto.getEmail(), dto.getId());

        if (emailExiste) {
            throw new IllegalArgumentException("E-mail '" + dto.getEmail() + "' já está em uso.");
        }

        Usuario usuario = dto.getId() != null
            ? buscarPorId(dto.getId())
            : new Usuario();

        usuario.setNome(dto.getNome().trim());
        usuario.setEmail(dto.getEmail().trim().toLowerCase());
        usuario.setPerfil(dto.getPerfil());
        usuario.setAtivo(dto.getAtivo() != null ? dto.getAtivo() : true);

        // Senha: apenas atualiza se informada
        if (dto.getSenha() != null && !dto.getSenha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        } else if (dto.getId() == null) {
            throw new IllegalArgumentException("Senha obrigatória para novo usuário.");
        }

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void toggleAtivo(Long id) {
        Usuario u = buscarPorId(id);
        u.setAtivo(!u.getAtivo());
        usuarioRepository.save(u);
    }
}
