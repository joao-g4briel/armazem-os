package com.armazemos.armazem.dto;

import com.armazemos.armazem.enums.UnidadeMedida;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProdutoDTO {

    private Long id;

    @NotBlank(message = "Código é obrigatório")
    @Size(max = 50)
    private String codigo;

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 200)
    private String nome;

    private String descricao;

    @NotNull(message = "Unidade é obrigatória")
    private UnidadeMedida unidade;

    @DecimalMin(value = "0.0")
    private BigDecimal precoCusto;

    @DecimalMin(value = "0.0")
    private BigDecimal precoVenda;

    @DecimalMin(value = "0.0")
    private BigDecimal estoqueMinimo;

    @DecimalMin(value = "0.0")
    private BigDecimal estoqueMaximo;

    private String localizacao;
    private Long categoriaId;
    private Long fornecedorId;
    private Boolean ativo;
}
