# 🔎 Farejador de Concursos (BA)

Bot automatizado em **Java + Spring Boot** desenvolvido para monitorar novos concursos públicos publicados no blog de **Sites de concursos públicos** (com foco no estado da **Bahia, mas para outros também**), estruturar as informações principais e enviar notificações diretamente para um canal no **Telegram**.

## 🎯 Motivo do Projeto

Acompanhar diariamente editais e atualizações de concursos em sites de notícias exige tempo e atenção constante. O **Farejador de Concursos** nasceu da necessidade de automatizar esse monitoramento, centralizando apenas os alertas relevantes em um único canal de comunicação e garantindo que nenhum edital novo passe despercebido.

## 💡 A Dor que Ele Resolve

* Perda de tempo acessando manualmente o site todos os dias para checar novidades;
* Risco de perder prazos de inscrição ou atualizações importantes por falta de acompanhamento;
* Informações espalhadas no texto da notícia (vagas, salário, banca e prazo), exigindo leitura completa para extrair o básico;
* Falta de um registro persistente para evitar alertas repetidos sobre o mesmo concurso.

## 🛠️ Tecnologias Utilizadas

* **Java** & **Spring Boot** (Spring Scheduling, Spring Data JPA, `RestClient`)
* **Jsoup** (Web Scraping em duas etapas)
* **Regex** (extração estruturada de vagas, salário, banca organizadora e data final de inscrição)
* **Lombok** (redução de boilerplate)
* **PostgreSQL** hospedado no **Supabase**
* **Telegram Bot API** (envio automatizado das notificações)
* **Render** (hospedagem e deploy contínuo)

## ⚡ Eficiência e Benefícios ao Usuário Final

* **Automação 24/7:** Funciona sem intervenção humana, mantendo o usuário sempre à frente na preparação para novos certames na Bahia (ou outras regiões, de acordo com a sua necessidade);
* **Coleta inteligente em duas etapas:** lê primeiro o card da listagem (`div.row.list-post`) e só acessa a página interna da matéria (`div.col-12.col-3-5-l`) quando algum dado está faltando, economizando requisições e tempo;
* **Sem duplicidade:** verifica pelo link no Supabase antes de salvar, garantindo que o mesmo concurso não seja notificado duas vezes;
* **Leve e barato para hospedar:** dispensa navegadores pesados (como Selenium ou Playwright), rodando tranquilamente em ambientes com memória reduzida como o Render;
* **Leitura rápida no Telegram:** entrega os dados essenciais já padronizados e com link direto para o edital.

## 🏗️ Arquitetura do Sistema

O projeto segue uma arquitetura em camadas baseada no ecossistema Spring Boot, separando scraping, regras de negócio, persistência e notificação.

### Componentes da Arquitetura

| Componente | Responsabilidade |
| --- | --- |
| `PaginaConcurso` (`ConcursoScraper`) | Acessa o blog do Gran Cursos com Jsoup, extrai os cards e complementa dados faltantes dentro de cada matéria usando Regex. |
| `ConcursoService` | Orquestra o ciclo agendado (`@Scheduled`), evita duplicados (`salvarSeNovo`) e gerencia a fila de envio (`notificacaoPendente`). |
| `ConcursoRepository` | Interface Spring Data JPA responsável pela comunicação com o PostgreSQL (Supabase), checando links existentes e buscando registros pendentes. |
| `TelegramService` | Formata a mensagem final e envia via HTTP POST (`RestClient`) para a API do Telegram. |
| `Concurso` | Entidade que representa o concurso no banco de dados (título, órgão, banca organizadora, estado, vagas, salário, prazo de inscrição, link e status `notificado`). |

### Fluxo de Execução

1. O agendador (`@Scheduled(fixedRate = 43200000)`) dispara `buscarENotificar()` a cada 12 horas.
2. O scraper (`PaginaConcurso`) lê a página de concursos da Bahia (e de outros estados) de concursos e coleta os posts recentes.
3. Para cada concurso com campo ausente, o bot acessa o link da matéria e extrai os detalhes complementares via Regex.
4. `salvarSeNovo()` verifica se o `linkConcurso` já existe no Supabase; se for novo, salva com `notificado = false`.
5. `notificacaoPendente()` busca os registros com `notificado = false`, envia via `TelegramService` e atualiza o status para `true`.

## 📩 Estrutura da Notificação no Telegram

```text
Novo Concurso Encontrado!
Título: ...
Banca: ...
Estado: BA
Vagas: ...
Salário: R$ ...
Inscrições até: ...
Link do Edital:
https://blog.sitedoconcurso.com.br/...
```

*(Campos ausentes na matéria são exibidos como `Não informado`.)*

## ⚙️ Variáveis de Ambiente

Para executar o projeto localmente ou em produção (ex.: Render), configure as seguintes variáveis de ambiente:

| Variável | Descrição |
| --- | --- |
| `TELEGRAM_BOT_TOKEN` | Token gerado pelo `@BotFather` no Telegram |
| `TELEGRAM_CHAT_ID` | ID do canal ou chat de destino das notificações |
| `SPRING_DATASOURCE_URL` | URL JDBC de conexão com o banco PostgreSQL (Supabase) |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco de dados |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco de dados |

## 📄 Licença

Este projeto é de uso educacional e pessoal. Sinta-se à vontade para explorar, adaptar para outros estados ou contribuir com melhorias nos padrões de extração.
