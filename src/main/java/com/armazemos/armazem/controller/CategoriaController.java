package com.armazemos.armazem.controller;

import com.armazemos.armazem.entity.Categoria;
import com.armazemos.armazem.repository.CategoriaRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaRepository categoriaRepository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias",  categoriaRepository.findAll());
        model.addAttribute("paginaAtiva", "categorias");
        return "categoria/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("categoria",   new Categoria());
        model.addAttribute("paginaAtiva", "categorias");
        return "categoria/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Categoria cat = categoriaRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada"));
        model.addAttribute("categoria",   cat);
        model.addAttribute("paginaAtiva", "categorias");
        return "categoria/form";
    }

    @PostMapping("/salvar")
    public String salvar(
            @Valid @ModelAttribute("categoria") Categoria categoria,
            BindingResult result,
            Model model,
            RedirectAttributes ra) {

        if (result.hasErrors()) {
            model.addAttribute("paginaAtiva", "categorias");
            return "categoria/form";
        }

        // Validação de nome único
        boolean nomeExiste = categoria.getId() == null
            ? categoriaRepository.existsByNomeIgnoreCase(categoria.getNome())
            : categoriaRepository.existsByNomeIgnoreCaseAndIdNot(categoria.getNome(), categoria.getId());

        if (nomeExiste) {
            result.rejectValue("nome", "duplicate", "Já existe uma categoria com este nome.");
            model.addAttribute("paginaAtiva", "categorias");
            return "categoria/form";
        }

        categoriaRepository.save(categoria);
        ra.addFlashAttribute("sucesso", "Categoria salva com sucesso!");
        return "redirect:/categorias";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        Categoria cat = categoriaRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada"));
        cat.setAtivo(!cat.getAtivo());
        categoriaRepository.save(cat);
        ra.addFlashAttribute("sucesso", "Status da categoria atualizado.");
        return "redirect:/categorias";
    }
}
