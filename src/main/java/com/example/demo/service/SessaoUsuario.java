package com.example.demo.service;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import com.example.demo.entidade.Usuario;

/**
 * Usuário logado desta sessão HTTP. Antes era um campo global no controller,
 * o que fazia o último login valer para todo mundo.
 */
@Component
@SessionScope
public class SessaoUsuario {

    private Usuario usuario;

    public Usuario getUsuario() {
        return usuario;
    }

    public void entrar(Usuario usuario) {
        this.usuario = usuario;
    }

    public void sair() {
        this.usuario = null;
    }

    public boolean isAdmin() {
        return usuario != null
                && usuario.getRole() != null
                && "ADMIN".equalsIgnoreCase(usuario.getRole());
    }
}
