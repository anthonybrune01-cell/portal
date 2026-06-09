package com.example.demo.service;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

@Component
public class SessionCounterService implements HttpSessionListener {

    private final AtomicInteger activeSessions = new AtomicInteger(0);

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        activeSessions.incrementAndGet();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        activeSessions.decrementAndGet();
    }

    public int getActiveSessionsCount() {
        return activeSessions.get();
    }

    // Método para simular sessões ativas para teste
    public void setActiveSessions(int count) {
        activeSessions.set(count);
    }

    // Método para incrementar manualmente (para teste)
    public void incrementSessions() {
        activeSessions.incrementAndGet();
    }

    // Método para decrementar manualmente (para teste)
    public void decrementSessions() {
        activeSessions.decrementAndGet();
    }
}