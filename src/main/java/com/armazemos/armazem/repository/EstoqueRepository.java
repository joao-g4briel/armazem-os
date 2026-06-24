package com.armazemos.armazem.repository;

import com.armazemos.armazem.entity.Estoque;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EstoqueRepository extends JpaRepository<Estoque, Long> {

    Optional<Estoque> findByProdutoId(Long produtoId);

    @Query("""
        SELECT e FROM Estoque e
        JOIN FETCH e.produto p
        LEFT JOIN FETCH p.categoria
        WHERE e.quantidade <= p.estoqueMinimo
          AND p.ativo = true
        ORDER BY e.quantidade ASC
        """)
    List<Estoque> findProdutosAbaixoMinimo();

    @Query("""
    SELECT e FROM Estoque e
    JOIN FETCH e.produto p
    LEFT JOIN FETCH p.categoria
    WHERE p.ativo = true
      AND (:busca IS NULL 
           OR LOWER(p.nome) LIKE LOWER(CONCAT('%', COALESCE(CAST(:busca AS text), ''), '%'))
           OR LOWER(p.codigo) LIKE LOWER(CONCAT('%', COALESCE(CAST(:busca AS text), ''), '%')))
    """)
    Page<Estoque> findAllComProduto(@Param("busca") String busca, Pageable pageable);

    @Query("SELECT COUNT(e) FROM Estoque e WHERE e.quantidade <= e.produto.estoqueMinimo AND e.produto.ativo = true")
    long countAbaixoMinimo();

    @Query("SELECT COUNT(e) FROM Estoque e WHERE e.quantidade = 0 AND e.produto.ativo = true")
    long countZerado();
}
