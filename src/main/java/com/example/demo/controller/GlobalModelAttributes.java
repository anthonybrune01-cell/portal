package com.example.demo.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.demo.entidade.Usuario;
import com.example.demo.service.SessaoUsuario;

import lombok.RequiredArgsConstructor;

/**
 * Expõe o usuário logado (e o papel) para todas as telas, permitindo um shell
 * de navegação consistente. O estado de sessão agora é por sessão HTTP.
 */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final SessaoUsuario sessao;

    @ModelAttribute("me")
    public Usuario me() {
        return sessao.getUsuario();
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {
        return sessao.isAdmin();
    }
}
