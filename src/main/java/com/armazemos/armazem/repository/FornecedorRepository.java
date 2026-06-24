package com.armazemos.armazem.repository;

import com.armazemos.armazem.entity.Fornecedor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    List<Fornecedor> findByAtivoTrueOrderByRazaoSocial();

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdNot(String cnpj, Long id);

    @Query("""
    SELECT f FROM Fornecedor f
    WHERE f.ativo = true
      AND (:busca IS NULL 
           OR LOWER(f.razaoSocial) LIKE LOWER(CONCAT('%', COALESCE(CAST(:busca AS text), ''), '%'))
           OR LOWER(f.nomeFantasia) LIKE LOWER(CONCAT('%', COALESCE(CAST(:busca AS text), ''), '%'))
           OR f.cnpj LIKE CONCAT('%', COALESCE(CAST(:busca AS text), ''), '%'))
    ORDER BY f.razaoSocial
    """)
    Page<Fornecedor> buscar(@Param("busca") String busca, Pageable pageable);
}
