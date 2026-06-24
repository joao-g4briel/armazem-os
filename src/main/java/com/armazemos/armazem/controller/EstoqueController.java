package com.armazemos.armazem.controller;

import com.armazemos.armazem.dto.MovimentacaoDTO;
import com.armazemos.armazem.enums.TipoMovimentacao;
import com.armazemos.armazem.repository.ProdutoRepository;
import com.armazemos.armazem.service.EstoqueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/estoque")
@RequiredArgsConstructor
public class EstoqueController {

    private final EstoqueService estoqueService;
    private final ProdutoRepository produtoRepository;

    @GetMapping
    public String listar(
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        var pageable = PageRequest.of(page, 20, Sort.by("produto.nome"));
        model.addAttribute("estoques",    estoqueService.listar(busca, pageable));
        model.addAttribute("busca",       busca);
        model.addAttribute("paginaAtiva", "estoque");
        return "estoque/lista";
    }

    @GetMapping("/movimentacoes")
    public String movimentacoes(
            @RequestParam(required = false) Long produtoId,
            @RequestParam(required = false) TipoMovimentacao tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime ate,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        // Força ordenação correta para native query
        var pageable = PageRequest.of(page, 30, Sort.by(Sort.Direction.DESC, "criadoEm"));

        model.addAttribute("movimentacoes",
                estoqueService.listarMovimentacoes(produtoId, tipo, de, ate, pageable));

        model.addAttribute("produtos",      produtoRepository.findAll());
        model.addAttribute("tipos",         TipoMovimentacao.values());
        model.addAttribute("filtroTipo",    tipo);
        model.addAttribute("filtroProduto", produtoId);
        model.addAttribute("paginaAtiva",   "estoque");
        return "estoque/movimentacoes";
    }

    @GetMapping("/movimentar")
    public String formMovimentar(
            @RequestParam(required = false) Long produtoId,
            Model model) {

        MovimentacaoDTO dto = new MovimentacaoDTO();
        dto.setProdutoId(produtoId);

        model.addAttribute("movimentacao", dto);
        model.addAttribute("produtos",     produtoRepository.findAll(Sort.by("nome")));
        model.addAttribute("tipos",        TipoMovimentacao.values());
        model.addAttribute("paginaAtiva",  "estoque");
        return "estoque/form-movimentacao";
    }

    @PostMapping("/movimentar")
    public String registrar(
            @Valid @ModelAttribute("movimentacao") MovimentacaoDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes ra) {

        if (result.hasErrors()) {
            model.addAttribute("produtos", produtoRepository.findAll(Sort.by("nome")));
            model.addAttribute("tipos",    TipoMovimentacao.values());
            model.addAttribute("paginaAtiva", "estoque");
            return "estoque/form-movimentacao";
        }

        try {
            estoqueService.registrarMovimentacao(dto);
            ra.addFlashAttribute("sucesso", "Movimentação registrada com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/estoque";
    }
}
