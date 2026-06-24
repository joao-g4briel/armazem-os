package com.armazemos.armazem.dto;

import com.armazemos.armazem.enums.TipoMovimentacao;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MovimentacaoDTO {

    @NotNull(message = "Produto é obrigatório")
    private Long produtoId;

    @NotNull(message = "Tipo é obrigatório")
    private TipoMovimentacao tipo;

    @NotNull(message = "Quantidade é obrigatória")
    @DecimalMin(value = "0.001", message = "Quantidade deve ser maior que zero")
    private BigDecimal quantidade;

    private BigDecimal custoUnitario;

    @Size(max = 255)
    private String motivo;

    @Size(max = 100)
    private String documentoRef;
}
