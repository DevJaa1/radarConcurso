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
                    .get();

            Elements elementos = doc.select("div.na");

            for (Element el : elementos) {
                Element linkEl = el.selectFirst("div.ca a");
                if (linkEl == null) {
                    continue;
                }

                String titulo = linkEl.text().trim();
                String link = linkEl.attr("abs:href");

                Element estadoEl = el.selectFirst("div.cc");
                String uf = estadoEl != null ? estadoEl.text().trim() : "";

                boolean ehBahia = uf.equalsIgnoreCase("BA")
                        || link.toLowerCase().contains("-ba-")
                        || titulo.toUpperCase().endsWith("- BA")
                        || titulo.toUpperCase().contains(" - BA ");

                if (!ehBahia) {
                    continue;
                }

                Element infoEl = el.selectFirst("div.cd");
                Element dataEl = el.selectFirst("div.ce");

                String vagas = null;
                String salario = null;

                if (infoEl != null) {
                    String infoTexto = infoEl.text().trim();

                    // Extrai só o número de vagas (ex: "4 vagas")
                    Matcher mVagas = Pattern.compile("(\\d+\\s*vagas?)", Pattern.CASE_INSENSITIVE).matcher(infoTexto);
                    if (mVagas.find()) {
                        vagas = mVagas.group(1);
                    }

                    // Extrai só o valor do salário (ex: "3.851,00")
                    Matcher mSalario = Pattern.compile("R\\$\\s*([\\d.,]+)").matcher(infoTexto);
                    if (mSalario.find()) {
                        salario = mSalario.group(1);
                    }
                }

                String dataFim = dataEl != null ? dataEl.text().trim() : null;

                Concurso c = Concurso.builder()
                        .nomeConcurso(titulo)
                        .orgao(titulo)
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
            throw new RuntimeException("ERRO AO ACESSAR O SITE PCI Concursos", e);
        }

        return lista;
    }
}