package com.armazemos.armazem.service;

import com.armazemos.armazem.dto.ProdutoDTO;
import com.armazemos.armazem.entity.Categoria;
import com.armazemos.armazem.entity.Estoque;
import com.armazemos.armazem.entity.Fornecedor;
import com.armazemos.armazem.entity.Produto;
import com.armazemos.armazem.repository.CategoriaRepository;
import com.armazemos.armazem.repository.EstoqueRepository;
import com.armazemos.armazem.repository.FornecedorRepository;
import com.armazemos.armazem.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final FornecedorRepository fornecedorRepository;
    private final EstoqueRepository estoqueRepository;

    public Page<Produto> listar(String busca, Long categoriaId, Pageable pageable) {
        return produtoRepository.buscar(busca, categoriaId, pageable);
    }

    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + id));
    }

    @Transactional
    public Produto salvar(ProdutoDTO dto) {
        validarCodigo(dto.getCodigo(), dto.getId());

        Produto produto = dto.getId() != null
            ? buscarPorId(dto.getId())
            : new Produto();

        produto.setCodigo(dto.getCodigo().trim().toUpperCase());
        produto.setNome(dto.getNome().trim());
        produto.setDescricao(dto.getDescricao());
        produto.setUnidade(dto.getUnidade());
        produto.setPrecoCusto(dto.getPrecoCusto() != null ? dto.getPrecoCusto() : BigDecimal.ZERO);
        produto.setPrecoVenda(dto.getPrecoVenda() != null ? dto.getPrecoVenda() : BigDecimal.ZERO);
        produto.setEstoqueMinimo(dto.getEstoqueMinimo() != null ? dto.getEstoqueMinimo() : BigDecimal.ZERO);
        produto.setEstoqueMaximo(dto.getEstoqueMaximo());
        produto.setLocalizacao(dto.getLocalizacao());
        produto.setAtivo(dto.getAtivo() != null ? dto.getAtivo() : true);

        if (dto.getCategoriaId() != null) {
            Categoria cat = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria inválida"));
            produto.setCategoria(cat);
        } else {
            produto.setCategoria(null);
        }

        if (dto.getFornecedorId() != null) {
            Fornecedor forn = fornecedorRepository.findById(dto.getFornecedorId())
                .orElseThrow(() -> new IllegalArgumentException("Fornecedor inválido"));
            produto.setFornecedor(forn);
        } else {
            produto.setFornecedor(null);
        }

        Produto salvo = produtoRepository.save(produto);

        // cria registro de estoque zerado ao cadastrar produto novo
        if (dto.getId() == null) {
            Estoque estoque = Estoque.builder()
                .produto(salvo)
                .quantidade(BigDecimal.ZERO)
                .build();
            estoqueRepository.save(estoque);
        }

        return salvo;
    }

    @Transactional
    public void inativar(Long id) {
        Produto p = buscarPorId(id);
        p.setAtivo(false);
        produtoRepository.save(p);
    }

    public long totalAtivos() {
        return produtoRepository.countByAtivoTrue();
    }

    private void validarCodigo(String codigo, Long idAtual) {
        if (idAtual == null && produtoRepository.existsByCodigo(codigo.trim().toUpperCase())) {
            throw new IllegalArgumentException("Código '" + codigo + "' já está em uso.");
        }
        if (idAtual != null && produtoRepository.existsByCodigoAndIdNot(codigo.trim().toUpperCase(), idAtual)) {
            throw new IllegalArgumentException("Código '" + codigo + "' já está em uso.");
        }
    }
}
