package com.farejador.farejador_concurso.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.farejador.farejador_concurso.model.Concurso;
import com.farejador.farejador_concurso.repository.ConcursoRepository;
import com.farejador.farejador_concurso.service.ConcursoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/concursos")
@RequiredArgsConstructor
public class ConcursoController {

    private final ConcursoRepository repository;
    private final ConcursoService service;

    @GetMapping
    public List<Concurso> listar() {
        return repository.findAll();
    }


    @PostMapping
    public Concurso criar(@RequestBody Concurso concurso) {
        Concurso salvo = repository.save(concurso);
        service.notificacaoPendente();
        return salvo;
    }


}
