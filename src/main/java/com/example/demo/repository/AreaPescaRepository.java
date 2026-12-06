package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entidade.AreaPesca;

public interface AreaPescaRepository extends JpaRepository<AreaPesca, Long> {

    List<AreaPesca> findAllByOrderByTipoAscNomeAsc();

    List<AreaPesca> findByAtivoTrueOrderByNomeAsc();
}
