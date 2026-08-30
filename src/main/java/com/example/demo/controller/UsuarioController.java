package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entidade.Usuario;
import com.example.demo.service.UsuarioService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping(value = "/usuario")
public class UsuarioController {

    private final TelasController telas;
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
            @RequestParam String senha) {

        boolean valido = service.login(email, senha);
        telas.setMe(service.findByEmail(email));


        if (valido) {
            return "redirect:/painelpescador?nome=" + telas.getMe().getNome();
        } else {
            return "redirect:/login?erro=true";

        }

    }



}
