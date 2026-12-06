package com.example.demo.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entidade.AreaPesca;
import com.example.demo.repository.AreaPescaRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AreaPescaService {

    public static final List<String> TIPOS = List.of(
            AreaPesca.TIPO_PERMITIDA,
            AreaPesca.TIPO_PROIBIDA,
            AreaPesca.TIPO_PRESERVACAO);

    private static final ObjectMapper JSON = new ObjectMapper();

    private final AreaPescaRepository repository;

    public List<AreaPesca> listarTodas() {
        return repository.findAllByOrderByTipoAscNomeAsc();
    }

    public List<AreaPesca> listarAtivas() {
        return repository.findByAtivoTrueOrderByNomeAsc();
    }

    public Optional<AreaPesca> buscar(Long id) {
        return repository.findById(id);
    }

    public long contarPorTipo(List<AreaPesca> areas, String tipo) {
        return areas.stream().filter(area -> tipo.equalsIgnoreCase(area.getTipo())).count();
    }

    /**
     * Valida e salva a área. O autor só é gravado na criação.
     *
     * @throws IllegalArgumentException com mensagem pronta para a tela.
     */
    @Transactional
    public AreaPesca salvar(AreaPesca area, String autor) {
        validarCampos(area);
        area.setCoordenadas(normalizar(area.getCoordenadas()));

        if (area.getId() == null) {
            area.setDataCriacao(new java.sql.Timestamp(System.currentTimeMillis()));
            area.setCriadoPor(autor);
        } else {
            AreaPesca existente = repository.findById(area.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Área não encontrada."));
            area.setDataCriacao(existente.getDataCriacao());
            area.setCriadoPor(existente.getCriadoPor());
        }

        return repository.save(area);
    }

    @Transactional
    public void alternarStatus(Long id) {
        AreaPesca area = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Área não encontrada."));
        area.setAtivo(!area.isAtivo());
        repository.save(area);
    }

    @Transactional
    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Área não encontrada.");
        }
        repository.deleteById(id);
    }

    /** Formato pronto para o JavaScript do mapa público. */
    public List<Map<String, Object>> paraMapa(List<AreaPesca> areas) {
        List<Map<String, Object>> saida = new ArrayList<>();
        for (AreaPesca area : areas) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", area.getId());
            item.put("nome", area.getNome());
            item.put("tipo", area.getTipo());
            item.put("descricao", area.getDescricao());
            item.put("pontos", pontos(area));
            saida.add(item);
        }
        return saida;
    }

    /** Lê as coordenadas salvas. Nunca devolve null. */
    public List<List<Double>> pontos(AreaPesca area) {
        if (area == null || area.getCoordenadas() == null || area.getCoordenadas().isBlank()) {
            return List.of();
        }
        try {
            return JSON.readValue(area.getCoordenadas(), new TypeReference<List<List<Double>>>() {
            });
        } catch (Exception ex) {
            return List.of();
        }
    }

    private void validarCampos(AreaPesca area) {
        if (area.getNome() == null || area.getNome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome da área.");
        }
        if (area.getNome().length() > 120) {
            throw new IllegalArgumentException("O nome da área deve ter no máximo 120 caracteres.");
        }
        if (area.getTipo() == null || !TIPOS.contains(area.getTipo().toUpperCase())) {
            throw new IllegalArgumentException("Escolha um tipo de área válido.");
        }
        area.setTipo(area.getTipo().toUpperCase());
        if (area.getDescricao() != null && area.getDescricao().length() > 1000) {
            throw new IllegalArgumentException("A descrição deve ter no máximo 1000 caracteres.");
        }
        area.setNome(area.getNome().trim());
    }

    /** Aceita JSON [[lat,lng],...] e devolve o JSON canônico arredondado. */
    public String normalizar(String bruto) {
        if (bruto == null || bruto.isBlank()) {
            throw new IllegalArgumentException("Desenhe pelo menos 3 pontos no mapa para formar a área.");
        }
        try {
            JsonNode raiz = JSON.readTree(bruto);
            if (!raiz.isArray() || raiz.size() < 3) {
                throw new IllegalArgumentException("A área precisa de pelo menos 3 pontos no mapa.");
            }
            List<List<Double>> pontos = new ArrayList<>();
            for (JsonNode ponto : raiz) {
                if (!ponto.isArray() || ponto.size() != 2
                        || !ponto.get(0).isNumber() || !ponto.get(1).isNumber()) {
                    throw new IllegalArgumentException("Coordenadas inválidas. Clique no mapa para definir os pontos.");
                }
                double lat = ponto.get(0).asDouble();
                double lng = ponto.get(1).asDouble();
                if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
                    throw new IllegalArgumentException("Coordenadas fora do intervalo permitido.");
                }
                pontos.add(List.of(arredondar(lat), arredondar(lng)));
            }
            return JSON.writeValueAsString(pontos);
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Não foi possível ler as coordenadas do mapa.");
        }
    }

    private double arredondar(double valor) {
        return Math.round(valor * 100000d) / 100000d;
    }
}
