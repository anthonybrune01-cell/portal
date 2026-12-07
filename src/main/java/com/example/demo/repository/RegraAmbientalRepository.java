package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entidade.RegraAmbiental;

public interface RegraAmbientalRepository extends JpaRepository<RegraAmbiental, Long> {
    boolean existsByEspecie_Id(Long especieId);
}
