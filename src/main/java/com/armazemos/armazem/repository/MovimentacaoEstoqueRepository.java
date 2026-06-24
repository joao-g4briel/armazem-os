package com.armazemos.armazem.repository;

import com.armazemos.armazem.entity.MovimentacaoEstoque;
import com.armazemos.armazem.enums.TipoMovimentacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {

    @Query(value = """
        SELECT m.* 
        FROM movimentacoes_estoque m
        JOIN produtos p ON p.id = m.produto_id
        LEFT JOIN usuarios u ON u.id = m.usuario_id
        WHERE 1=1
          AND (:produtoId IS NULL OR p.id = :produtoId)
          AND (:tipo IS NULL OR m.tipo = :tipo)
          AND (:de IS NULL OR m.criado_em >= :de)
          AND (:ate IS NULL OR m.criado_em <= :ate)
        """,
            countQuery = """
        SELECT COUNT(*) 
        FROM movimentacoes_estoque m
        WHERE 1=1
          AND (:produtoId IS NULL OR m.produto_id = :produtoId)
          AND (:tipo IS NULL OR m.tipo = :tipo)
          AND (:de IS NULL OR m.criado_em >= :de)
          AND (:ate IS NULL OR m.criado_em <= :ate)
        """,
            nativeQuery = true)
    Page<MovimentacaoEstoque> filtrar(
            @Param("produtoId") Long produtoId,
            @Param("tipo") TipoMovimentacao tipo,
            @Param("de") LocalDateTime de,
            @Param("ate") LocalDateTime ate,
            Pageable pageable
    );

    List<MovimentacaoEstoque> findTop10ByOrderByCriadoEmDesc();

    @Query("SELECT COUNT(m) FROM MovimentacaoEstoque m WHERE m.criadoEm >= :inicio")
    long countDesde(@Param("inicio") LocalDateTime inicio);
}