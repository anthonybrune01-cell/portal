package com.example.demo.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.entidade.Captura;
import com.example.demo.entidade.Foto;
import com.example.demo.repository.CapturaRepository;
import com.example.demo.repository.FotoRepository;
import com.example.demo.repository.PescariaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CapturaService {

    private final CapturaRepository capturaRepository;
    private final PescariaRepository pescariaRepository;
    private final FotoRepository fotoRepository;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    public Captura salvar(Captura captura, Long pescariaId, MultipartFile[] fotos) throws IOException {
        if (pescariaId != null) {
            pescariaRepository.findById(pescariaId).ifPresent(captura::setPescaria);
        }

        Captura capturaSalva = capturaRepository.save(captura);

        if (fotos != null) {
            for (MultipartFile foto : fotos) {
                if (foto == null || foto.isEmpty()) {
                    continue;
                }

                String nomeArquivo = salvarArquivo(foto);
                Foto fotoEntidade = new Foto();
                fotoEntidade.setPescaria(capturaSalva.getPescaria());
                fotoEntidade.setCaminhoArquivo("/uploads/" + nomeArquivo);
                fotoEntidade.setDescricao("Foto da captura " + capturaSalva.getId());
                fotoEntidade.setDataUpload(Timestamp.from(Instant.now()));
                fotoRepository.save(fotoEntidade);
            }
        }

        return capturaSalva;
    }

    public void deletar(Long id) {
        capturaRepository.deleteById(id);
    }

    private String salvarArquivo(MultipartFile arquivo) throws IOException {
        Path diretorio = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(diretorio);

        String nomeSeguro = StringUtils.cleanPath(arquivo.getOriginalFilename());
        String nomeArquivo = UUID.randomUUID() + "_" + nomeSeguro;

        Path destino = diretorio.resolve(nomeArquivo);
        Files.copy(arquivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

        return nomeArquivo;
    }
}
