package com.armazemos.armazem.config;

import com.armazemos.armazem.entity.Usuario;
import com.armazemos.armazem.enums.PerfilUsuario;
import com.armazemos.armazem.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String emailAdmin = "admin@armazem.com";

        if (usuarioRepository.findByEmail(emailAdmin).isEmpty()) {
            Usuario admin = Usuario.builder()
                    .nome("Administrador")
                    .email(emailAdmin)
                    .senha(passwordEncoder.encode("admin123"))
                    .perfil(PerfilUsuario.ADMIN)
                    .ativo(true)
                    .build();

            usuarioRepository.save(admin);
            System.out.println("✅ Usuário ADMIN criado com senha 'admin123'");
        } else {
            // Atualiza a senha do admin existente (útil para corrigir hash errado)
            usuarioRepository.findByEmail(emailAdmin).ifPresent(admin -> {
                admin.setSenha(passwordEncoder.encode("admin123"));
                usuarioRepository.save(admin);
                System.out.println("🔄 Senha do ADMIN atualizada para 'admin123'");
            });
        }
    }
}