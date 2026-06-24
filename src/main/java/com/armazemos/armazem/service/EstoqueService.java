package com.armazemos.armazem.service;

import com.armazemos.armazem.dto.MovimentacaoDTO;
import com.armazemos.armazem.entity.Estoque;
import com.armazemos.armazem.entity.MovimentacaoEstoque;
import com.armazemos.armazem.entity.Produto;
import com.armazemos.armazem.entity.Usuario;
import com.armazemos.armazem.enums.TipoMovimentacao;
import com.armazemos.armazem.repository.EstoqueRepository;
import com.armazemos.armazem.repository.MovimentacaoEstoqueRepository;
import com.armazemos.armazem.repository.ProdutoRepository;
import com.armazemos.armazem.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EstoqueService {

    private final EstoqueRepository estoqueRepository;
    private final ProdutoRepository produtoRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final UsuarioRepository usuarioRepository;

    public List<Estoque> listarAbaixoMinimo() {
        return estoqueRepository.findProdutosAbaixoMinimo();
    }

    public Page<Estoque> listar(String busca, Pageable pageable) {
        return estoqueRepository.findAllComProduto(busca, pageable);
    }

    public Page<MovimentacaoEstoque> listarMovimentacoes(
            Long produtoId, TipoMovimentacao tipo,
            LocalDateTime de, LocalDateTime ate,
            Pageable pageable) {
        return movimentacaoRepository.filtrar(produtoId, tipo, de, ate, pageable);
    }

    public List<MovimentacaoEstoque> ultimasMovimentacoes() {
        return movimentacaoRepository.findTop10ByOrderByCriadoEmDesc();
    }

    @Transactional
    public MovimentacaoEstoque registrarMovimentacao(MovimentacaoDTO dto) {
        Produto produto = produtoRepository.findById(dto.getProdutoId())
            .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));

        Estoque estoque = estoqueRepository.findByProdutoId(produto.getId())
            .orElseGet(() -> Estoque.builder().produto(produto).quantidade(BigDecimal.ZERO).build());

        BigDecimal saldoAnterior = estoque.getQuantidade();
        BigDecimal novoSaldo = calcularNovoSaldo(saldoAnterior, dto.getQuantidade(), dto.getTipo());

        if (novoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                "Saldo insuficiente. Disponível: " + saldoAnterior + " " + produto.getUnidade().getCodigo()
            );
        }

        estoque.setQuantidade(novoSaldo);
        estoqueRepository.save(estoque);

        Usuario usuario = obterUsuarioLogado();

        MovimentacaoEstoque mov = MovimentacaoEstoque.builder()
            .produto(produto)
            .usuario(usuario)
            .tipo(dto.getTipo())
            .quantidade(dto.getQuantidade())
            .custoUnitario(dto.getCustoUnitario())
            .motivo(dto.getMotivo())
            .documentoRef(dto.getDocumentoRef())
            .saldoAnterior(saldoAnterior)
            .saldoPosterior(novoSaldo)
            .build();

        return movimentacaoRepository.save(mov);
    }

    private BigDecimal calcularNovoSaldo(BigDecimal saldoAtual, BigDecimal qtd, TipoMovimentacao tipo) {
        return switch (tipo) {
            case ENTRADA, DEVOLUCAO -> saldoAtual.add(qtd);
            case SAIDA              -> saldoAtual.subtract(qtd);
            case AJUSTE             -> qtd; // ajuste define o saldo diretamente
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

    // KPIs para dashboard
    public long countAbaixoMinimo()  { return estoqueRepository.countAbaixoMinimo(); }
    public long countZerado()        { return estoqueRepository.countZerado(); }
    public long countMovHoje()       { return movimentacaoRepository.countDesde(LocalDateTime.now().toLocalDate().atStartOfDay()); }
}
