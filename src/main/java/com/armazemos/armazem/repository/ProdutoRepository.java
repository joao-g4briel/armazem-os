package com.armazemos.armazem.repository;

import com.armazemos.armazem.entity.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    Optional<Produto> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    @Query("""
    SELECT p FROM Produto p
    LEFT JOIN FETCH p.categoria c
    LEFT JOIN FETCH p.fornecedor f
    WHERE p.ativo = true
      AND (:busca IS NULL 
           OR LOWER(p.nome) LIKE LOWER(CONCAT('%', COALESCE(CAST(:busca AS text), ''), '%'))
           OR LOWER(p.codigo) LIKE LOWER(CONCAT('%', COALESCE(CAST(:busca AS text), ''), '%')))
      AND (:categoriaId IS NULL OR c.id = :categoriaId)
    ORDER BY p.nome
    """)
    Page<Produto> buscar(
            @Param("busca") String busca,
            @Param("categoriaId") Long categoriaId,
            Pageable pageable
    );

    long countByAtivoTrue();
}