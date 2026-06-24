package com.armazemos.armazem.controller;

import com.armazemos.armazem.dto.ProdutoDTO;
import com.armazemos.armazem.entity.Produto;
import com.armazemos.armazem.enums.UnidadeMedida;
import com.armazemos.armazem.repository.CategoriaRepository;
import com.armazemos.armazem.repository.FornecedorRepository;
import com.armazemos.armazem.service.ProdutoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/produtos")
@RequiredArgsConstructor
public class ProdutoController {

    private final ProdutoService produtoService;
    private final CategoriaRepository categoriaRepository;
    private final FornecedorRepository fornecedorRepository;

    @GetMapping
    public String listar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        var pageable = PageRequest.of(page, 20, Sort.by("nome"));
        model.addAttribute("produtos",     produtoService.listar(busca, categoriaId, pageable));
        model.addAttribute("categorias",   categoriaRepository.findByAtivoTrueOrderByNome());
        model.addAttribute("busca",        busca);
        model.addAttribute("categoriaId",  categoriaId);
        model.addAttribute("paginaAtiva",  "produtos");
        return "produto/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("produto",     new ProdutoDTO());
        model.addAttribute("categorias",  categoriaRepository.findByAtivoTrueOrderByNome());
        model.addAttribute("fornecedores",fornecedorRepository.findByAtivoTrueOrderByRazaoSocial());
        model.addAttribute("unidades",    UnidadeMedida.values());
        model.addAttribute("paginaAtiva", "produtos");
        return "produto/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Produto p = produtoService.buscarPorId(id);
        ProdutoDTO dto = mapToDTO(p);

        model.addAttribute("produto",     dto);
        model.addAttribute("categorias",  categoriaRepository.findByAtivoTrueOrderByNome());
        model.addAttribute("fornecedores",fornecedorRepository.findByAtivoTrueOrderByRazaoSocial());
        model.addAttribute("unidades",    UnidadeMedida.values());
        model.addAttribute("paginaAtiva", "produtos");
        return "produto/form";
    }

    @PostMapping("/salvar")
    public String salvar(
            @Valid @ModelAttribute("produto") ProdutoDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes ra) {

        if (result.hasErrors()) {
            model.addAttribute("categorias",   categoriaRepository.findByAtivoTrueOrderByNome());
            model.addAttribute("fornecedores", fornecedorRepository.findByAtivoTrueOrderByRazaoSocial());
            model.addAttribute("unidades",     UnidadeMedida.values());
            model.addAttribute("paginaAtiva",  "produtos");
            return "produto/form";
        }

        try {
            produtoService.salvar(dto);
            ra.addFlashAttribute("sucesso", "Produto salvo com sucesso!");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/produtos";
    }

    @PostMapping("/{id}/inativar")
    public String inativar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            produtoService.inativar(id);
            ra.addFlashAttribute("sucesso", "Produto inativado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/produtos";
    }

    private ProdutoDTO mapToDTO(Produto p) {
        return ProdutoDTO.builder()
            .id(p.getId())
            .codigo(p.getCodigo())
            .nome(p.getNome())
            .descricao(p.getDescricao())
            .unidade(p.getUnidade())
            .precoCusto(p.getPrecoCusto())
            .precoVenda(p.getPrecoVenda())
            .estoqueMinimo(p.getEstoqueMinimo())
            .estoqueMaximo(p.getEstoqueMaximo())
            .localizacao(p.getLocalizacao())
            .categoriaId(p.getCategoria() != null ? p.getCategoria().getId() : null)
            .fornecedorId(p.getFornecedor() != null ? p.getFornecedor().getId() : null)
            .ativo(p.getAtivo())
            .build();
    }
}
