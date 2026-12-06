package com.example.demo.config;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.demo.service.SessaoUsuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * Só ADMIN entra em /admin/**. Pescador e visitante são devolvidos ao login.
 */
@Component
@RequiredArgsConstructor
public class AdminInterceptor implements HandlerInterceptor {

    private final SessaoUsuario sessao;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if (sessao.isAdmin()) {
            return true;
        }
        String destino = sessao.getUsuario() != null ? "/painelpescador" : "/";
        response.sendRedirect(request.getContextPath() + destino + "?acesso=negado");
        return false;
    }
}
