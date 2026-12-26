package com.farejador.farejador_concurso.service;

import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.farejador.farejador_concurso.model.Concurso;
import com.farejador.farejador_concurso.repository.ConcursoRepository;
import com.farejador.farejador_concurso.scraper.ConcursoScraper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConcursoService {

    private final ConcursoRepository concursoRepository;
    private final TelegramService telegramService;
    private final List<ConcursoScraper> scrapers;

    public void salvarSeNovo(Concurso conc) {
        if (!concursoRepository.existsByLinkConcurso(conc.getLinkConcurso())) {
            concursoRepository.save(conc);
        }
    }

    // Sem @Scheduled aqui para não rodar em paralelo com buscarENotificar()
    public void notificacaoPendente() {
        List<Concurso> pendentes = concursoRepository.findByNotificadoFalse();

        if(!pendentes.isEmpty()){
            Concurso c = pendentes.get(0);
            telegramService.enviarNotificacao(c);
            c.setNotificado(true);
            concursoRepository.save(c);
        }
    }
//43200000 tempo de exercicio
    @Scheduled(fixedRate = 4000)
    public void buscarENotificar() {
        for (ConcursoScraper scraper : scrapers) {
            try {
                List<Concurso> encontrados = scraper.buscarConcursos();
                for (Concurso c : encontrados) {
                    salvarSeNovo(c);
                }
            } catch (Exception e) {
                System.err.println("Erro ao buscar em: " + scraper.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        notificacaoPendente();
    }
}
