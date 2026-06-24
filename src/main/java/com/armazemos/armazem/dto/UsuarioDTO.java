package com.armazemos.armazem.dto;

import com.armazemos.armazem.enums.PerfilUsuario;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UsuarioDTO {

    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 150)
    private String nome;

    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "E-mail inválido")
    @Size(max = 150)
    private String email;

    @Size(min = 6, message = "Senha deve ter no mínimo 6 caracteres")
    private String senha; // null = manter senha atual

    @NotNull(message = "Perfil é obrigatório")
    private PerfilUsuario perfil;

    private Boolean ativo;
}
