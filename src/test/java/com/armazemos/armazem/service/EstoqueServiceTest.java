package com.armazemos.armazem.service;

import com.armazemos.armazem.dto.MovimentacaoDTO;
import com.armazemos.armazem.entity.*;
import com.armazemos.armazem.enums.TipoMovimentacao;
import com.armazemos.armazem.enums.UnidadeMedida;
import com.armazemos.armazem.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EstoqueServiceTest {

    @InjectMocks private EstoqueService estoqueService;
    @Mock private EstoqueRepository estoqueRepository;
    @Mock private ProdutoRepository produtoRepository;
    @Mock private MovimentacaoEstoqueRepository movimentacaoRepository;
    @Mock private UsuarioRepository usuarioRepository;

    private Produto produto;
    private Estoque estoque;

    @BeforeEach
    void setup() {
        produto = Produto.builder()
            .id(1L)
            .codigo("CIM-001")
            .nome("Cimento CP-II 50kg")
            .unidade(UnidadeMedida.SC)
            .estoqueMinimo(new BigDecimal("10"))
            .build();

        estoque = Estoque.builder()
            .id(1L)
            .produto(produto)
            .quantidade(new BigDecimal("50"))
            .build();
    }

    @Test
    @DisplayName("Deve registrar entrada aumentando o saldo")
    void deveRegistrarEntrada() {
        var dto = MovimentacaoDTO.builder()
            .produtoId(1L)
            .tipo(TipoMovimentacao.ENTRADA)
            .quantidade(new BigDecimal("20"))
            .motivo("Compra NF-123")
            .build();

        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(estoqueRepository.findByProdutoId(1L)).thenReturn(Optional.of(estoque));
        when(estoqueRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(movimentacaoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var mov = estoqueService.registrarMovimentacao(dto);

        assertThat(mov.getSaldoAnterior()).isEqualByComparingTo("50");
        assertThat(mov.getSaldoPosterior()).isEqualByComparingTo("70");
        assertThat(mov.getTipo()).isEqualTo(TipoMovimentacao.ENTRADA);
        verify(estoqueRepository).save(argThat(e -> e.getQuantidade().compareTo(new BigDecimal("70")) == 0));
    }

    @Test
    @DisplayName("Deve registrar saída diminuindo o saldo")
    void deveRegistrarSaida() {
        var dto = MovimentacaoDTO.builder()
            .produtoId(1L)
            .tipo(TipoMovimentacao.SAIDA)
            .quantidade(new BigDecimal("15"))
            .motivo("Consumo obra #45")
            .build();

        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(estoqueRepository.findByProdutoId(1L)).thenReturn(Optional.of(estoque));
        when(estoqueRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(movimentacaoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var mov = estoqueService.registrarMovimentacao(dto);

        assertThat(mov.getSaldoPosterior()).isEqualByComparingTo("35");
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar saída com saldo insuficiente")
    void deveLancarExcecaoSaldoInsuficiente() {
        estoque.setQuantidade(new BigDecimal("5")); // menos do que vai sair

        var dto = MovimentacaoDTO.builder()
            .produtoId(1L)
            .tipo(TipoMovimentacao.SAIDA)
            .quantidade(new BigDecimal("20"))
            .build();

        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(estoqueRepository.findByProdutoId(1L)).thenReturn(Optional.of(estoque));

        assertThatThrownBy(() -> estoqueService.registrarMovimentacao(dto))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Saldo insuficiente");
    }

    @Test
    @DisplayName("Ajuste deve definir o saldo diretamente")
    void deveAjustarSaldoDiretamente() {
        var dto = MovimentacaoDTO.builder()
            .produtoId(1L)
            .tipo(TipoMovimentacao.AJUSTE)
            .quantidade(new BigDecimal("100"))
            .motivo("Inventário anual")
            .build();

        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(estoqueRepository.findByProdutoId(1L)).thenReturn(Optional.of(estoque));
        when(estoqueRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(movimentacaoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var mov = estoqueService.registrarMovimentacao(dto);

        assertThat(mov.getSaldoPosterior()).isEqualByComparingTo("100");
        assertThat(mov.getSaldoAnterior()).isEqualByComparingTo("50");
    }
}
