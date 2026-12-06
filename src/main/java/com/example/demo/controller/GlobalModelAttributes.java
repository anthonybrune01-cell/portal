package com.example.demo.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.demo.entidade.Usuario;

import lombok.RequiredArgsConstructor;

/**
 * Expõe o usuário logado (e o papel) para todas as telas, permitindo um shell
 * de navegação consistente. O estado de sessão do projeto é global por enquanto.
 */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final TelasController telas;

    @ModelAttribute("me")
    public Usuario me() {
        return telas.getMe();
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {
        Usuario usuario = telas.getMe();
        return usuario != null && "ADMIN".equalsIgnoreCase(usuario.getRole());
    }
}
