package com.armazemos.armazem.repository;

import com.armazemos.armazem.entity.MovimentacaoEstoque;
import com.armazemos.armazem.enums.TipoMovimentacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {

    // Busca os IDs paginados (sem JOIN FETCH — evita conflito com Pageable Sort)
    @Query("""
        SELECT m.id FROM MovimentacaoEstoque m
        JOIN m.produto p
        WHERE (:produtoId IS NULL OR p.id = :produtoId)
          AND (:tipo IS NULL OR m.tipo = :tipo)
          AND (:de  IS NULL OR m.criadoEm >= :de)
          AND (:ate IS NULL OR m.criadoEm <= :ate)
        ORDER BY m.criadoEm DESC
        """)
    Page<Long> filtrarIds(
        @Param("produtoId") Long produtoId,
        @Param("tipo")      TipoMovimentacao tipo,
        @Param("de")        LocalDateTime de,
        @Param("ate")       LocalDateTime ate,
        Pageable pageable
    );

    // Hidrata os objetos pelos IDs (com JOIN FETCH para evitar N+1)
    @Query("""
        SELECT m FROM MovimentacaoEstoque m
        JOIN FETCH m.produto p
        LEFT JOIN FETCH m.usuario u
        WHERE m.id IN :ids
        ORDER BY m.criadoEm DESC
        """)
    List<MovimentacaoEstoque> findByIdInComFetch(@Param("ids") List<Long> ids);

    // Últimas 10 movimentações para o dashboard
    @Query("""
        SELECT m FROM MovimentacaoEstoque m
        JOIN FETCH m.produto p
        LEFT JOIN FETCH m.usuario u
        ORDER BY m.criadoEm DESC
        """)
    List<MovimentacaoEstoque> findUltimas10(Pageable pageable);

    @Query("SELECT COUNT(m) FROM MovimentacaoEstoque m WHERE m.criadoEm >= :inicio")
    long countDesde(@Param("inicio") LocalDateTime inicio);
}
