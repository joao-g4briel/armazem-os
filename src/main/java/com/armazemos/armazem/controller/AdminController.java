package com.armazemos.armazem.controller;

import com.armazemos.armazem.dto.UsuarioDTO;
import com.armazemos.armazem.entity.Usuario;
import com.armazemos.armazem.enums.PerfilUsuario;
import com.armazemos.armazem.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UsuarioService usuarioService;

    @GetMapping("/usuarios")
    public String listar(Model model) {
        model.addAttribute("usuarios",   usuarioService.listarTodos());
        model.addAttribute("paginaAtiva","usuarios");
        return "admin/usuarios";
    }

    @GetMapping("/usuarios/novo")
    public String novo(Model model) {
        model.addAttribute("usuario",    new UsuarioDTO());
        model.addAttribute("perfis",     PerfilUsuario.values());
        model.addAttribute("paginaAtiva","usuarios");
        return "admin/usuario-form";
    }

    @GetMapping("/usuarios/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Usuario u = usuarioService.buscarPorId(id);
        UsuarioDTO dto = UsuarioDTO.builder()
            .id(u.getId())
            .nome(u.getNome())
            .email(u.getEmail())
            .perfil(u.getPerfil())
            .ativo(u.getAtivo())
            .build();

        model.addAttribute("usuario",    dto);
        model.addAttribute("perfis",     PerfilUsuario.values());
        model.addAttribute("paginaAtiva","usuarios");
        return "admin/usuario-form";
    }

    @PostMapping("/usuarios/salvar")
    public String salvar(
            @Valid @ModelAttribute("usuario") UsuarioDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes ra) {

        if (result.hasErrors()) {
            model.addAttribute("perfis",     PerfilUsuario.values());
            model.addAttribute("paginaAtiva","usuarios");
            return "admin/usuario-form";
        }

        try {
            usuarioService.salvar(dto);
            ra.addFlashAttribute("sucesso", "Usuário salvo com sucesso!");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        usuarioService.toggleAtivo(id);
        ra.addFlashAttribute("sucesso", "Status do usuário atualizado.");
        return "redirect:/admin/usuarios";
    }
}
