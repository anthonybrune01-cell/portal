package com.example.demo.controller;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.entidade.Captura;
import com.example.demo.service.CapturaService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/capturas")
public class CapturaController {

    private final TelasController telas;
    private final CapturaService capturaService;

    @PostMapping("/salvar")
    public String salvarCaptura(
            Captura captura,
            @RequestParam(value = "pescariaId", required = false) Long pescariaId,
            @RequestParam(value = "fotos", required = false) MultipartFile[] fotos
    ) throws IOException {
        capturaService.salvar(captura, pescariaId, fotos);

        String nome = telas.getMe() != null ? telas.getMe().getNome() : null;
        if (nome != null && !nome.isEmpty()) {
            return "redirect:/painelpescador?nome=" + nome;
        }
        return "redirect:/painelpescador";
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> apagarCaptura(@PathVariable Long id) {
        capturaService.deletar(id);
        return ResponseEntity.ok().build();
    }
}

