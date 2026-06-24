package com.armazemos.armazem.service;

import com.armazemos.armazem.dto.MovimentacaoDTO;
import com.armazemos.armazem.entity.*;
import com.armazemos.armazem.enums.TipoMovimentacao;
import com.armazemos.armazem.repository.*;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class EstoqueService {

    private final EstoqueRepository estoqueRepository;
    private final ProdutoRepository produtoRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final UsuarioRepository usuarioRepository;

    public EstoqueService(EstoqueRepository estoqueRepository,
                          ProdutoRepository produtoRepository,
                          MovimentacaoEstoqueRepository movimentacaoRepository,
                          UsuarioRepository usuarioRepository) {
        this.estoqueRepository     = estoqueRepository;
        this.produtoRepository     = produtoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.usuarioRepository     = usuarioRepository;
    }

    public List<Estoque> listarAbaixoMinimo() {
        return estoqueRepository.findProdutosAbaixoMinimo();
    }

    public Page<Estoque> listar(String busca, Pageable pageable) {
        return estoqueRepository.findAllComProduto(busca, pageable);
    }

    /**
     * Busca paginada de movimentações usando estratégia de dois passos:
     * 1) busca IDs paginados (sem JOIN FETCH — Hibernate traduz ORDER BY corretamente)
     * 2) hidrata os objetos pelos IDs (com JOIN FETCH)
     */
    public Page<MovimentacaoEstoque> listarMovimentacoes(
            Long produtoId, TipoMovimentacao tipo,
            LocalDateTime de, LocalDateTime ate,
            Pageable pageable) {

        // Pageable SEM sort — o ORDER BY está fixo na query JPQL
        Pageable semSort = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());

        Page<Long> paginaIds = movimentacaoRepository.filtrarIds(
                produtoId, tipo, de, ate, semSort);

        if (paginaIds.isEmpty()) {
            return new PageImpl<>(Collections.emptyList(), pageable, 0);
        }

        List<MovimentacaoEstoque> movs = movimentacaoRepository
                .findByIdInComFetch(paginaIds.getContent());

        return new PageImpl<>(movs, pageable, paginaIds.getTotalElements());
    }

    public List<MovimentacaoEstoque> ultimasMovimentacoes() {
        return movimentacaoRepository.findUltimas10(PageRequest.of(0, 10));
    }

    @Transactional
    public MovimentacaoEstoque registrarMovimentacao(MovimentacaoDTO dto) {
        Produto produto = produtoRepository.findById(dto.getProdutoId())
            .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));

        Estoque estoque = estoqueRepository.findByProdutoId(produto.getId())
            .orElseGet(() -> new Estoque(produto));

        BigDecimal saldoAnterior = estoque.getQuantidade();
        BigDecimal novoSaldo = calcularNovoSaldo(saldoAnterior, dto.getQuantidade(), dto.getTipo());

        if (novoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                "Saldo insuficiente. Disponível: " + saldoAnterior
                + " " + produto.getUnidade().getCodigo());
        }

        estoque.setQuantidade(novoSaldo);
        estoqueRepository.save(estoque);

        MovimentacaoEstoque mov = new MovimentacaoEstoque();
        mov.setProduto(produto);
        mov.setUsuario(obterUsuarioLogado());
        mov.setTipo(dto.getTipo());
        mov.setQuantidade(dto.getQuantidade());
        mov.setCustoUnitario(dto.getCustoUnitario());
        mov.setMotivo(dto.getMotivo());
        mov.setDocumentoRef(dto.getDocumentoRef());
        mov.setSaldoAnterior(saldoAnterior);
        mov.setSaldoPosterior(novoSaldo);

        return movimentacaoRepository.save(mov);
    }

    private BigDecimal calcularNovoSaldo(BigDecimal atual, BigDecimal qtd, TipoMovimentacao tipo) {
        return switch (tipo) {
            case ENTRADA, DEVOLUCAO -> atual.add(qtd);
            case SAIDA              -> atual.subtract(qtd);
            case AJUSTE             -> qtd;
        };
    }

    private Usuario obterUsuarioLogado() {
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            return usuarioRepository.findByEmail(email).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    public long countAbaixoMinimo() { return estoqueRepository.countAbaixoMinimo(); }
    public long countZerado()       { return estoqueRepository.countZerado(); }
    public long countMovHoje()      {
        return movimentacaoRepository.countDesde(
            LocalDateTime.now().toLocalDate().atStartOfDay());
    }
}
