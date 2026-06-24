package com.armazemos.armazem.config;

import com.armazemos.armazem.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalControllerAdvice {

    private final UsuarioRepository usuarioRepository;

    /**
     * Disponibiliza o nome do usuário logado para todos os templates.
     * O Spring Security já injeta o nome no sec:authentication, mas aqui
     * podemos disponibilizar dados extras (ex: nome completo).
     */
    @ModelAttribute("usuarioLogadoNome")
    public String usuarioLogadoNome(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        return usuarioRepository.findByEmail(auth.getName())
            .map(u -> u.getNome())
            .orElse(auth.getName());
    }
}
