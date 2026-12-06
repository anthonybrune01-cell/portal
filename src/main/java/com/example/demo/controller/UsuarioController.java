package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entidade.Usuario;
import com.example.demo.service.SessaoUsuario;
import com.example.demo.service.UsuarioService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping(value = "/usuario")
public class UsuarioController {

    private final SessaoUsuario sessao;
    private final UsuarioService service;

    @PostMapping
    public String save(@ModelAttribute Usuario usuario,
                       @RequestParam String confirmarSenha,
                       RedirectAttributes redirectAttributes) {

        if (usuario.getSenha() == null || !usuario.getSenha().equals(confirmarSenha)) {
            redirectAttributes.addFlashAttribute("erroCadastro", "As senhas não coincidem.");
            return "redirect:/";
        }

        service.save(usuario);

        return "redirect:/";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String senha,
            @RequestParam(defaultValue = "pescador") String tipoAcesso,
            RedirectAttributes redirectAttributes) {

        boolean valido = service.login(email, senha);
        Usuario usuario = service.findByEmail(email);


        if (valido) {
            boolean administrador = "ADMIN".equalsIgnoreCase(usuario.getRole());
            boolean acessoAdmin = "admin".equalsIgnoreCase(tipoAcesso);

            if (acessoAdmin && !administrador) {
                redirectAttributes.addFlashAttribute("erroLogin", "Este usuário não possui acesso administrativo.");
                return "redirect:/";
            }

            if (!acessoAdmin && administrador) {
                redirectAttributes.addFlashAttribute("erroLogin", "Selecione a opção Administrador para entrar.");
                return "redirect:/";
            }

            sessao.entrar(usuario);
            if (administrador) {
                return "redirect:/admin";
            }
            return "redirect:/painelpescador";
        } else {
            redirectAttributes.addFlashAttribute("erroLogin", "E-mail ou senha inválidos.");
            return "redirect:/";

        }

    }

    @PostMapping("/atualizar")
    public String atualizar(@ModelAttribute Usuario usuario, RedirectAttributes redirectAttributes) {
        Usuario logado = sessao.getUsuario();
        Long id = usuario.getId() != null ? usuario.getId() : (logado != null ? logado.getId() : null);

        if (id == null) {
            redirectAttributes.addFlashAttribute("message", "Faça login para atualizar o perfil.");
            return "redirect:/";
        }

        try {
            Usuario atualizado = service.update(id, usuario);
            sessao.entrar(atualizado);
            redirectAttributes.addFlashAttribute("message", "Perfil atualizado com sucesso.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("message", "Não foi possível atualizar: " + ex.getMessage());
        }

        return "redirect:/perfil";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        sessao.sair();
        HttpSession httpSession = request.getSession(false);
        if (httpSession != null) {
            httpSession.invalidate();
        }
        return "redirect:/";
    }

}
