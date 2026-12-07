package com.example.demo.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.entidade.Especie;
import com.example.demo.repository.CapturaRepository;
import com.example.demo.repository.EspecieRepository;
import com.example.demo.repository.RegraAmbientalRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EspecieService {

    private static final long TAMANHO_MAXIMO_FOTO = 2L * 1024 * 1024;

    private final EspecieRepository especieRepository;
    private final CapturaRepository capturaRepository;
    private final RegraAmbientalRepository regraAmbientalRepository;

    @Transactional(readOnly = true)
    public Especie buscar(Long id) {
        return especieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Peixe não encontrado."));
    }

    @Transactional
    public Especie criar(Especie especie, MultipartFile foto) throws IOException {
        validarNomeComum(especie.getNomeComum());
        especie.setId(null);
        especie.setNomeComum(especie.getNomeComum().trim());
        if (especie.getNomeCientifico() != null) {
            especie.setNomeCientifico(especie.getNomeCientifico().trim());
        }
        especie.setTamanhoMinimo(null);
        especie.setFotoDataUri(fotoComoDataUri(foto));
        return especieRepository.save(especie);
    }

    @Transactional
    public Especie atualizarDados(Long id, String nomeComum, String nomeCientifico, boolean protegida) {
        validarNomeComum(nomeComum);
        Especie especie = buscar(id);
        especie.setNomeComum(nomeComum.trim());
        especie.setNomeCientifico(nomeCientifico == null || nomeCientifico.isBlank()
                ? null : nomeCientifico.trim());
        especie.setProtegida(protegida);
        return especieRepository.save(especie);
    }

    @Transactional
    public Especie atualizarFoto(Long id, MultipartFile foto) throws IOException {
        Especie especie = buscar(id);
        especie.setFotoDataUri(fotoComoDataUri(foto));
        return especieRepository.save(especie);
    }

    @Transactional
    public void excluir(Long id) {
        Especie especie = buscar(id);
        boolean temCapturas = capturaRepository.existsByEspecie_Id(id);
        boolean temRegras = regraAmbientalRepository.existsByEspecie_Id(id);

        if (temCapturas || temRegras) {
            String vinculacoes = temCapturas && temRegras
                    ? "capturas e regras ambientais"
                    : temCapturas ? "capturas" : "regras ambientais";
            throw new IllegalArgumentException(
                    "Não é possível excluir este peixe porque existem " + vinculacoes + " vinculadas.");
        }

        especieRepository.delete(especie);
    }

    private void validarNomeComum(String nomeComum) {
        if (nomeComum == null || nomeComum.isBlank()) {
            throw new IllegalArgumentException("O nome comum do peixe é obrigatório.");
        }
    }

    private String fotoComoDataUri(MultipartFile foto) throws IOException {
        if (foto == null || foto.isEmpty()) {
            throw new IllegalArgumentException("Escolha uma foto do peixe.");
        }
        if (foto.getSize() > TAMANHO_MAXIMO_FOTO) {
            throw new IllegalArgumentException("A foto deve ter no máximo 2 MB.");
        }

        String tipo = foto.getContentType();
        if ("image/jpeg".equalsIgnoreCase(tipo)) {
            tipo = "image/jpeg";
        } else if ("image/png".equalsIgnoreCase(tipo)) {
            tipo = "image/png";
        } else {
            throw new IllegalArgumentException("Envie uma foto JPG ou PNG.");
        }

        byte[] bytes = foto.getBytes();
        boolean jpeg = bytes.length >= 3 && (bytes[0] & 0xff) == 0xff
                && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff;
        boolean png = bytes.length >= 8 && (bytes[0] & 0xff) == 0x89
                && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G';
        boolean imagemValida = ImageIO.read(new ByteArrayInputStream(bytes)) != null;

        if (("image/jpeg".equals(tipo) && !jpeg)
                || ("image/png".equals(tipo) && !png)
                || !imagemValida) {
            throw new IllegalArgumentException("O arquivo escolhido não é uma foto válida.");
        }

        return "data:" + tipo + ";base64," + Base64.getEncoder().encodeToString(bytes);
    }
}
