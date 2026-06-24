package com.armazemos.armazem.controller;

import com.armazemos.armazem.service.EstoqueService;
import com.armazemos.armazem.service.ProdutoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final ProdutoService produtoService;
    private final EstoqueService estoqueService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalProdutos",    produtoService.totalAtivos());
        model.addAttribute("abaixoMinimo",     estoqueService.countAbaixoMinimo());
        model.addAttribute("estoqueZerado",    estoqueService.countZerado());
        model.addAttribute("movHoje",          estoqueService.countMovHoje());
        model.addAttribute("alertas",          estoqueService.listarAbaixoMinimo());
        model.addAttribute("ultimasMov",       estoqueService.ultimasMovimentacoes());
        model.addAttribute("paginaAtiva",      "dashboard");
        return "dashboard/index";
    }
}
