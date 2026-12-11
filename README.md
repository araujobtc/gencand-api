# GenCand API

API do Organizador de Candidaturas, construída com Java, Spring Boot e PostgreSQL.

## Configuração local

Requisitos: Java 25 e PostgreSQL compatível com a função `uuidv7()` usada pela migration inicial.

Configure as variáveis de ambiente antes de iniciar a aplicação:

- `DATABASE_URL`: URL JDBC do PostgreSQL (padrão local: `jdbc:postgresql://localhost:5432/gencand`).
- `DATABASE_USER` e `DATABASE_PASSWORD`: credenciais do banco.
- `JWT_SECRET`: chave HMAC em Base64, com pelo menos 256 bits. Gere uma chave com `openssl rand -base64 32`.
- `JWT_EXPIRATION_MS`: validade do token em milissegundos (padrão: 3600000, uma hora).

A aplicação não define uma chave JWT padrão: `JWT_SECRET` é obrigatória. Não versione segredos nem os envie ao repositório.

Execute os testes com `mvn test` em um ambiente com Maven e Java 25 instalados. O repositório ainda não inclui Maven Wrapper.

## Autenticação

- `POST /api/auth/register`: cadastro aberto com senha armazenada usando BCrypt.
- `POST /api/auth/login`: autentica e retorna `accessToken`, `tokenType` e `expiresIn`.
- Envie o token nas demais rotas usando `Authorization: Bearer <accessToken>`.

## Plataformas

- `POST /api/plataformas`, `GET /api/plataformas`, `PUT /api/plataformas/{id}`.
- `PATCH /api/plataformas/{id}/ocultar` e `/restaurar`.
- `DELETE /api/plataformas/{id}?estrategia=MANTER_CANDIDATURAS`; estratégias alternativas: `OCULTAR_CANDIDATURAS` e `EXCLUIR_CANDIDATURAS`.
- O domínio do link preenche a plataforma automaticamente quando `plataformaId` não é informado.

## Entrevistas

- `POST /api/candidaturas/{id}/entrevistas`: cria entrevista e muda o status da candidatura para `ENTREVISTADA`, registrando o histórico.
- `GET /api/candidaturas/{id}/entrevistas`: lista as entrevistas e seus lembretes.
- `PUT` e `DELETE /api/candidaturas/{id}/entrevistas/{entrevistaId}`: atualiza ou remove uma entrevista.
- Tipos: `RH`, `TECNICA`, `GESTOR`, `GRUPO`, `FINAL`, `OUTRA` (com `tipoDetalhe`).
- Plataformas: `TEAMS`, `MEET`, `ZOOM`, `TELEFONE`, `OUTRA` (com `plataformaDetalhe`). Também podem ser informados link e endereço.
- Cada entrevista recebe os lembretes padrão configurados pela usuária; o padrão inicial é 1440 minutos (um dia) antes. É possível adicionar e remover lembretes por entrevista, entre 1 minuto e 30 dias.
- `PUT /api/configuracoes` aceita `lembretesEntrevistaMinutos`, uma lista de minutos antes da entrevista (ex.: `[10080, 2880, 120]`).

## Configurações

- `GET /api/configuracoes`: consulta as preferências da usuária.
- `PUT /api/configuracoes`: atualiza `periodoPadrao` (`MES`, `SEMESTRE`, `ANO`) e, opcionalmente, `lembretesEntrevistaMinutos`.

## Painel

- `GET /api/painel`: retorna o total de candidaturas, o total de entrevistas já realizadas, o total de candidaturas em andamento e a contagem por cada um dos onze status.

## Candidaturas

- `POST /api/candidaturas`, `GET /api/candidaturas`, `GET /api/candidaturas/{id}`, `PUT /api/candidaturas/{id}`, `DELETE /api/candidaturas/{id}`.
- `PATCH /api/candidaturas/{id}/ocultar`, `/restaurar`, `/status` e `/verifiquei-hoje`.
- `GET /api/candidaturas/{id}/historico-status`.

Todas as operações são limitadas aos dados da usuária autenticada.
