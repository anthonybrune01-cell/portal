package com.example.demo.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entidade.Captura;
import com.example.demo.entidade.Usuario;
import com.example.demo.repository.CapturaRepository;
import com.example.demo.repository.EspecieRepository;
import com.example.demo.service.AreaPescaService;
import com.example.demo.service.SessaoUsuario;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class TelasController {

    private final CapturaRepository capturaRepositorio;
    private final EspecieRepository especieRepositorio;
    private final AreaPescaService areaPescaService;
    private final SessaoUsuario sessao;

    @GetMapping
    public String home() {
        return "index";
    }

    @GetMapping(value = "/painelpescador")
    public String painelpescador(Model model, @RequestParam(required = false) String nome) {
        Usuario usuario = getMe();
        if (usuario != null && usuario.getNome() != null && !usuario.getNome().isBlank()) {
            nome = usuario.getNome();
        }
        if (nome == null || nome.isBlank()) {
            nome = "Visitante";
        }
        model.addAttribute("nome", nome);
        model.addAttribute("usuario", usuario);
        return "painelpescador";
    }

    @GetMapping("/perfil")
    public String perfil(Model model) {

        model.addAttribute("usuario", sessao.getUsuario());

        return "perfil";
    }

    @GetMapping(value = "registrocapitura")
    public String registrocapitura(Model model) {
        model.addAttribute("especies", especieRepositorio.findAll());

        model.addAttribute("dataAtual", LocalDate.now());
        return "registrocapitura";
    }


    @GetMapping("/historico-capturas")
    public String mostrarHistorico(Model model) {

        List<Captura> capturas = capturaRepositorio.findAll();
        model.addAttribute("capturas", capturas);

        return "historicocapturas";
    }
    @GetMapping("/mapa")
    public String mapaAreas(Model model) {
        model.addAttribute("capturas", capturaRepositorio.findAll());
        model.addAttribute("areasMapa", areaPescaService.paraMapa(areaPescaService.listarAtivas()));
        return "mapaareas";
    }
    @GetMapping("/normativas")
    public String normativas() {
        return "normativas";
    }




    public void setMe(Usuario me) {
        sessao.entrar(me);
    }

    public Usuario getMe() {
        return sessao.getUsuario();
    }
}
