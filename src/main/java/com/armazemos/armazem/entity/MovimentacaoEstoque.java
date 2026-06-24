package com.armazemos.armazem.entity;

import com.armazemos.armazem.enums.TipoMovimentacao;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimentacoes_estoque")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MovimentacaoEstoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimentacao tipo;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidade;

    @Column(name = "custo_unitario", precision = 12, scale = 2)
    private BigDecimal custoUnitario;

    @Column(length = 255)
    private String motivo;

    @Column(name = "documento_ref", length = 100)
    private String documentoRef;

    @Column(name = "saldo_anterior", nullable = false, precision = 12, scale = 3)
    @Builder.Default
    private BigDecimal saldoAnterior = BigDecimal.ZERO;

    @Column(name = "saldo_posterior", nullable = false, precision = 12, scale = 3)
    @Builder.Default
    private BigDecimal saldoPosterior = BigDecimal.ZERO;

    @Column(name = "criado_em", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime criadoEm = LocalDateTime.now();
}
