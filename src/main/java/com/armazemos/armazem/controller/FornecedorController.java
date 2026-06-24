package com.armazemos.armazem.controller;

import com.armazemos.armazem.entity.Fornecedor;
import com.armazemos.armazem.repository.FornecedorRepository;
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
@RequestMapping("/fornecedores")
@RequiredArgsConstructor
public class FornecedorController {

    private final FornecedorRepository fornecedorRepository;

    @GetMapping
    public String listar(
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        var pageable = PageRequest.of(page, 20, Sort.by("razaoSocial"));
        model.addAttribute("fornecedores", fornecedorRepository.buscar(busca, pageable));
        model.addAttribute("busca",        busca);
        model.addAttribute("paginaAtiva",  "fornecedores");
        return "fornecedor/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("fornecedor",  new Fornecedor());
        model.addAttribute("paginaAtiva", "fornecedores");
        return "fornecedor/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Fornecedor f = fornecedorRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Fornecedor não encontrado"));
        model.addAttribute("fornecedor",  f);
        model.addAttribute("paginaAtiva", "fornecedores");
        return "fornecedor/form";
    }

    @PostMapping("/salvar")
    public String salvar(
            @Valid @ModelAttribute("fornecedor") Fornecedor fornecedor,
            BindingResult result,
            Model model,
            RedirectAttributes ra) {

        if (result.hasErrors()) {
            model.addAttribute("paginaAtiva", "fornecedores");
            return "fornecedor/form";
        }

        // Validar CNPJ único
        if (fornecedor.getCnpj() != null && !fornecedor.getCnpj().isBlank()) {
            boolean cnpjExiste = fornecedor.getId() == null
                ? fornecedorRepository.existsByCnpj(fornecedor.getCnpj())
                : fornecedorRepository.existsByCnpjAndIdNot(fornecedor.getCnpj(), fornecedor.getId());
            if (cnpjExiste) {
                result.rejectValue("cnpj", "duplicate", "CNPJ já cadastrado.");
                model.addAttribute("paginaAtiva", "fornecedores");
                return "fornecedor/form";
            }
        }

        fornecedorRepository.save(fornecedor);
        ra.addFlashAttribute("sucesso", "Fornecedor salvo com sucesso!");
        return "redirect:/fornecedores";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        Fornecedor f = fornecedorRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Fornecedor não encontrado"));
        f.setAtivo(!f.getAtivo());
        fornecedorRepository.save(f);
        ra.addFlashAttribute("sucesso", "Status do fornecedor atualizado.");
        return "redirect:/fornecedores";
    }
}
