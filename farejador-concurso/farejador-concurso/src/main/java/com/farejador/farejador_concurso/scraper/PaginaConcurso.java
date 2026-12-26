package com.farejador.farejador_concurso.scraper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import com.farejador.farejador_concurso.model.Concurso;

@Component
public class PaginaConcurso implements ConcursoScraper {
    @Override
    public List<Concurso> buscarConcursos() {
        List<Concurso> lista = new ArrayList<>();

        try {
            Document doc = Jsoup.connect("https://blog.grancursosonline.com.br/concursos/nordeste/bahia/")
                    .userAgent("Mozilla/5.0")
                    .timeout(15000)
                    .get();

            Elements elementos = doc.select("div.row.list-post");

            for (Element el : elementos) {
                Element linkEl = el.selectFirst("h2.heading-4 a");
                if (linkEl == null) {
                    continue;
                }

                String titulo = linkEl.text().trim();
                String link = linkEl.attr("abs:href");

                Element resumoEl = el.selectFirst("p.typo-medium a");
                String resumo = resumoEl != null ? resumoEl.text().trim() : "";

                String textoCard = titulo + " " + resumo;

                // Valores iniciais baseados no card
                String vagas = extrairRegex(textoCard, "(\\d+\\s*vagas?)");
                String salario = extrairRegex(textoCard,
                        "(?:sal[áa]rio|remunera[çc][ãa]o|ganhos?)[^.]{0,30}?R\\$\\s*([\\d.,]+)");
                String banca = extrairRegex(textoCard,
                        "(?:banca|organizador[a]?)\\s*[:\\-]?\\s*([A-ZÀ-Úa-zà-ú0-9\\s\\-]{2,40})");
                String dataFim = extrairRegex(textoCard,
                        "(?:inscri[çc][õo]es?[^.]{0,40}?at[ée]\\s*(?:o dia\\s*)?)(\\d{2}/\\d{2}/\\d{4})");

                // Só entra na matéria se faltar algum dado
                boolean faltaDados = vagas == null || salario == null || banca == null || dataFim == null;

                if (faltaDados) {
                    try {
                        Thread.sleep(1000); // pausa de 1s para evitar bloqueio
                        Document postDoc = Jsoup.connect(link)
                                .userAgent("Mozilla/5.0")
                                .timeout(15000)
                                .get();

                        // Coluna central da matéria no Gran Cursos
                        Element conteudoEl = postDoc.selectFirst("div.col-12.col-3-5-l");
                        String textoPost = conteudoEl != null ? conteudoEl.text() : postDoc.body().text();

                        if (vagas == null) {
                            vagas = extrairRegex(textoPost, "(\\d+\\s*(?:vagas?(?:\\s+imediatas)?|\\+\\s*CR))");
                        }

                        if (salario == null) {
                            // Tenta achar salário/remuneração para não confundir com taxa de inscrição
                            salario = extrairRegex(textoPost,
                                    "(?:sal[áa]rio|remunera[çc][ãa]o|ganhos?|subs[íi]dio|vencimento)[^.]{0,40}?R\\$\\s*([\\d.,]+)");
                        }

                        if (banca == null) {
                            banca = extrairRegex(textoPost,
                                    "banca(?:\\s+organizadora)?\\s*[:\\-]?\\s*([A-ZÀ-Ú][A-ZÀ-Úa-zà-ú0-9\\s\\-&/]{1,35}?)(?=[.,;\\n]|\\s+(?:Vagas|Cargo|Escolaridade|Inscri|Situa|Status))");
                        }

                        if (dataFim == null) {
                            dataFim = extrairRegex(textoPost,
                                    "(?:inscri[çc][õo]es?[^.]{0,50}?at[ée]\\s*(?:o dia\\s*)?)(\\d{2}/\\d{2}/\\d{4})");
                            if (dataFim == null) {
                                dataFim = extrairRegex(textoPost, "(?:at[ée]\\s*(?:o dia\\s*)?)(\\d{2}/\\d{2}/\\d{4})");
                            }
                        }

                    } catch (Exception e) {
                        System.err.println("Não foi possível detalhar o link: " + link + " | " + e.getMessage());
                    }
                }

                Concurso c = Concurso.builder()
                        .nomeConcurso(titulo)
                        .orgao(titulo)
                        .bancaOrganizadora(banca)
                        .estado("BA")
                        .vagas(vagas)
                        .salario(salario)
                        .dataFimInscricao(dataFim)
                        .linkConcurso(link)
                        .notificado(false)
                        .build();

                lista.add(c);
            }
        } catch (IOException e) {
            throw new RuntimeException("ERRO AO ACESSAR O SITE Gran Cursos", e);
        }

        return lista;
    }

    // Método auxiliar para não repetir Pattern/Matcher
    private String extrairRegex(String texto, String regex) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        Matcher m = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(texto);
        return m.find() ? m.group(1).trim() : null;
    }
}