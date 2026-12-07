package com.example.demo.controller;

import java.util.Base64;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.repository.EspecieRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class EspecieFotoController {

    private final EspecieRepository especieRepository;

    @GetMapping("/especies/{id}/foto")
    public ResponseEntity<byte[]> foto(@PathVariable Long id) {
        var especie = especieRepository.findById(id).orElse(null);
        String dataUri = especie == null ? null : especie.getFotoDataUri();
        if (dataUri == null) {
            return ResponseEntity.notFound().build();
        }

        String prefixo;
        MediaType tipo;
        if (dataUri.startsWith("data:image/jpeg;base64,")) {
            prefixo = "data:image/jpeg;base64,";
            tipo = MediaType.IMAGE_JPEG;
        } else if (dataUri.startsWith("data:image/png;base64,")) {
            prefixo = "data:image/png;base64,";
            tipo = MediaType.IMAGE_PNG;
        } else {
            return ResponseEntity.notFound().build();
        }

        try {
            byte[] bytes = Base64.getDecoder().decode(dataUri.substring(prefixo.length()));
            return ResponseEntity.ok().contentType(tipo).body(bytes);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.notFound().build();
        }
    }
}
