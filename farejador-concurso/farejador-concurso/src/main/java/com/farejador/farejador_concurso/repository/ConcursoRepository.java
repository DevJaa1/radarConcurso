package com.farejador.farejador_concurso.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.farejador.farejador_concurso.model.Concurso;
import java.util.List;


public interface ConcursoRepository extends JpaRepository <Concurso, Long>{

    boolean existsByLinkConcurso(String linkConcurso);
    List<Concurso> findByNotificadoFalse();


}
