package com.farejador.farejador_concurso.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.farejador.farejador_concurso.model.Concurso;

@Service
public class TelegramService {

    @Value("${telegram.bot.token}")
    private String token;

    @Value("${telegram.bot.chat-id}")
    private String chatId;

    private final RestClient restClient = RestClient.create();

    public void enviarNotificacao(Concurso c) {

        String salarioFormatado = c.getSalario() != null ? "R$ " + c.getSalario() : "Não informado";

        String mensagem = String.format(
            "Novo Concurso Encontrado!\n" +
            "Título: %s\n" +
            "Órgão: %s\n" +
            "Banca: %s\n" +
            "Estado: %s\n" +
            "Vagas: %s\n" +
            "Salário: R$ %s\n" +
            "Inscrições até: %s\n" +
            "Link do Edital:\n%s",
            valor(c.getNomeConcurso()),
            valor(c.getOrgao()),
            valor(c.getBancaOrganizadora()),
            valor(c.getEstado()),
            valor(c.getVagas()),
            valor(salarioFormatado),
            valor(c.getDataFimInscricao()),
            valor(c.getLinkConcurso())
        );

        String url = "https://api.telegram.org/bot" + token + "/sendMessage";

        Map<String, Object> body = Map.of(
            "chat_id", chatId,
            "text", mensagem
        );

        restClient.post()
                .uri(url)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }

    private String valor(Object v) {
        return v != null ? v.toString() : "Não informado";
    }

}