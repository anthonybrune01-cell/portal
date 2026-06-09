package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entidade.Foto;

public interface FotoRepository extends JpaRepository<Foto, Long> {
}
