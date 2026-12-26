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

    public void notificacaoPendente() {
        List<Concurso> pendentes = concursoRepository.findByNotificadoFalse();
        System.out.println("Pendentes encontrados: " + pendentes.size());

        if (!pendentes.isEmpty()) {
            Concurso c = pendentes.get(0);
            System.out.println("Enviando: " + c.getNomeConcurso());
            telegramService.enviarNotificacao(c);
            c.setNotificado(true);
            concursoRepository.save(c);
            System.out.println("Enviado e salvo como notificado!");
        }
    }

    // 60000 (1 min) só para teste; depois volte para 43200000 (12h)
    @Scheduled(fixedRate = 60000)
    public void buscarENotificar() {
        for (ConcursoScraper scraper : scrapers) {
            try {
                List<Concurso> encontrados = scraper.buscarConcursos();
                System.out.println("Encontrados no site: " + encontrados.size());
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
