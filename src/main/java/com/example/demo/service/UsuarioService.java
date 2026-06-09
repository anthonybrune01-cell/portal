package com.example.demo.service;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entidade.Usuario;
import com.example.demo.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repository;

    @Transactional
    public Usuario save(Usuario usuario) {
        if (usuario == null) {
            throw new RuntimeException("Usuário inválido!");
        }

        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw new RuntimeException("E-mail é obrigatório!");
        }

        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            throw new RuntimeException("Senha é obrigatória!");
        }

        Usuario existente = repository.findByEmail(usuario.getEmail());
        if (existente != null) {
            throw new RuntimeException("E-mail já cadastrado!");
        }

        if (usuario.getStatus() == null || usuario.getStatus().isBlank()) {
            usuario.setStatus("Ativa");
        }

        if (usuario.getRole() == null || usuario.getRole().isBlank()) {
            usuario.setRole("USER");
        }

        if (usuario.getDataCriacao() == null) {
            usuario.setDataCriacao(new Timestamp(System.currentTimeMillis()));
        }

        usuario.setAdmin("ADMIN".equalsIgnoreCase(usuario.getRole()));

        return repository.save(usuario);
    }

    public List<Usuario> findAll() {
        return repository.findAll();
    }

    @Transactional
    public boolean login(String email, String senha) {
        Usuario usuario = repository.findByEmail(email);

        if (usuario == null) {
            return false;
        }

        if (usuario.getSenha() != null && usuario.getSenha().equals(senha)) {
            usuario.setLastLogin(new Timestamp(System.currentTimeMillis()));
            repository.save(usuario);
            return true;
        }
        return false;
    }

    public Optional<Usuario> findById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Usuario update(Long id, Usuario usuarioAtualizado) {
        Usuario usuario = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado!"));

        if (usuarioAtualizado.getEmail() != null
            && !usuarioAtualizado.getEmail().equalsIgnoreCase(usuario.getEmail())) {
            Usuario outroUsuario = repository.findByEmail(usuarioAtualizado.getEmail());
            if (outroUsuario != null && !outroUsuario.getId().equals(id)) {
                throw new RuntimeException("E-mail já cadastrado!");
            }
        }

        if (usuarioAtualizado.getNome() != null && !usuarioAtualizado.getNome().isBlank()) {
            usuario.setNome(usuarioAtualizado.getNome());
        }

        if (usuarioAtualizado.getEmail() != null && !usuarioAtualizado.getEmail().isBlank()) {
            usuario.setEmail(usuarioAtualizado.getEmail());
        }

        if (usuarioAtualizado.getLogin() != null && !usuarioAtualizado.getLogin().isBlank()) {
            usuario.setLogin(usuarioAtualizado.getLogin());
        }

        if (usuarioAtualizado.getRole() != null && !usuarioAtualizado.getRole().isBlank()) {
            usuario.setRole(usuarioAtualizado.getRole());
        }

        if (usuarioAtualizado.getStatus() != null && !usuarioAtualizado.getStatus().isBlank()) {
            usuario.setStatus(usuarioAtualizado.getStatus());
        }

        if (usuarioAtualizado.getCpf() != null && !usuarioAtualizado.getCpf().isBlank()) {
            usuario.setCpf(usuarioAtualizado.getCpf());
        }

        if (usuarioAtualizado.getSenha() != null && !usuarioAtualizado.getSenha().isBlank()) {
            usuario.setSenha(usuarioAtualizado.getSenha());
        }

        usuario.setAdmin("ADMIN".equalsIgnoreCase(usuario.getRole()));

        return repository.save(usuario);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Usuário não encontrado!");
        }
        repository.deleteById(id);
    }

    @Transactional
    public void blockUser(Long id) {
        Usuario usuario = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado!"));
        usuario.setStatus("Suspensa");
        repository.save(usuario);
    }

    @Transactional
    public void unblockUser(Long id) {
        Usuario usuario = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado!"));
        usuario.setStatus("Ativa");
        repository.save(usuario);
    }

    public Usuario findByEmail(String email) {
        return repository.findByEmail(email);
    }

    public List<Usuario> search(String query) {
        List<Usuario> allUsers = findAll();
        if (query == null || query.trim().isEmpty()) {
            return allUsers;
        }

        String searchLower = query.toLowerCase();
        return allUsers.stream()
            .filter(u ->
                (u.getNome() != null && u.getNome().toLowerCase().contains(searchLower))
                    || (u.getEmail() != null && u.getEmail().toLowerCase().contains(searchLower))
                    || (u.getLogin() != null && u.getLogin().toLowerCase().contains(searchLower))
                    || (u.getRole() != null && u.getRole().toLowerCase().contains(searchLower)))
            .collect(Collectors.toList());
    }
}