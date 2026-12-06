package com.example.demo.entidade;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Área de pesca cadastrada pelo administrador.
 * As coordenadas são guardadas como JSON: [[lat,lng], [lat,lng], ...].
 */
@Data
@Entity
@Table(name = "areas_pesca")
public class AreaPesca {

    public static final String TIPO_PERMITIDA = "PERMITIDA";
    public static final String TIPO_PROIBIDA = "PROIBIDA";
    public static final String TIPO_PRESERVACAO = "PRESERVACAO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 20)
    private String tipo = TIPO_PERMITIDA;

    @Column(length = 1000)
    private String descricao;

    @Column(columnDefinition = "TEXT")
    private String coordenadas;

    private boolean ativo = true;

    @Column(length = 120)
    private String criadoPor;

    private Timestamp dataCriacao;
}
