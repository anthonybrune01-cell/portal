package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Optional;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import com.example.demo.entidade.Especie;
import com.example.demo.repository.CapturaRepository;
import com.example.demo.repository.EspecieRepository;
import com.example.demo.repository.RegraAmbientalRepository;

class EspecieServiceTest {

    private final EspecieRepository especieRepository = mock(EspecieRepository.class);
    private final CapturaRepository capturaRepository = mock(CapturaRepository.class);
    private final RegraAmbientalRepository regraAmbientalRepository = mock(RegraAmbientalRepository.class);
    private final EspecieService service = new EspecieService(
            especieRepository, capturaRepository, regraAmbientalRepository);

    @Test
    void atualizaDadosSemSubstituirFotoNemTamanhoMinimo() {
        Especie especie = new Especie();
        especie.setId(7L);
        especie.setFotoDataUri("data:image/png;base64,original");
        especie.setTamanhoMinimo(35.0);
        when(especieRepository.findById(7L)).thenReturn(Optional.of(especie));
        when(especieRepository.save(especie)).thenReturn(especie);

        service.atualizarDados(7L, "  Tambaqui ", "  Colossoma macropomum ", true);

        assertEquals("Tambaqui", especie.getNomeComum());
        assertEquals("Colossoma macropomum", especie.getNomeCientifico());
        assertTrue(especie.isProtegida());
        assertEquals("data:image/png;base64,original", especie.getFotoDataUri());
        assertEquals(35.0, especie.getTamanhoMinimo());
    }

    @Test
    void substituiFotoDaEspecieExistente() throws IOException {
        Especie especie = new Especie();
        especie.setId(7L);
        especie.setFotoDataUri("data:image/png;base64,anterior");
        when(especieRepository.findById(7L)).thenReturn(Optional.of(especie));
        when(especieRepository.save(especie)).thenReturn(especie);

        service.atualizarFoto(7L, fotoPng());

        assertTrue(especie.getFotoDataUri().startsWith("data:image/png;base64,"));
        assertNotEquals("data:image/png;base64,anterior", especie.getFotoDataUri());
        verify(especieRepository).save(especie);
    }

    @Test
    void excluiEspecieSemCapturasOuRegrasVinculadas() {
        Especie especie = new Especie();
        especie.setId(7L);
        when(especieRepository.findById(7L)).thenReturn(Optional.of(especie));
        when(capturaRepository.existsByEspecie_Id(7L)).thenReturn(false);
        when(regraAmbientalRepository.existsByEspecie_Id(7L)).thenReturn(false);

        service.excluir(7L);

        verify(especieRepository).delete(especie);
    }

    @Test
    void impedeExclusaoQuandoHaCapturasVinculadas() {
        Especie especie = new Especie();
        especie.setId(7L);
        when(especieRepository.findById(7L)).thenReturn(Optional.of(especie));
        when(capturaRepository.existsByEspecie_Id(7L)).thenReturn(true);
        when(regraAmbientalRepository.existsByEspecie_Id(7L)).thenReturn(false);

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class, () -> service.excluir(7L));

        assertTrue(erro.getMessage().contains("capturas"));
    }

    @Test
    void impedeExclusaoQuandoHaRegrasAmbientaisVinculadas() {
        Especie especie = new Especie();
        especie.setId(7L);
        when(especieRepository.findById(7L)).thenReturn(Optional.of(especie));
        when(capturaRepository.existsByEspecie_Id(7L)).thenReturn(false);
        when(regraAmbientalRepository.existsByEspecie_Id(7L)).thenReturn(true);

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class, () -> service.excluir(7L));

        assertTrue(erro.getMessage().contains("regras ambientais"));
    }

    private MockMultipartFile fotoPng() throws IOException {
        BufferedImage imagem = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(imagem, "png", output);
        return new MockMultipartFile("foto", "peixe.png", "image/png", output.toByteArray());
    }
}
