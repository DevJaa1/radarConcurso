package com.farejador.farejador_concurso.scraper;

import java.util.List;

import com.farejador.farejador_concurso.model.Concurso;

public interface ConcursoScraper {
    List<Concurso> buscarConcursos();

}
