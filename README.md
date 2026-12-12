# GenCand API

API do Organizador de Candidaturas, construída com Java, Spring Boot e PostgreSQL.

## Configuração local

Requisitos: Java 25 e PostgreSQL compatível com a função `uuidv7()` usada pela migration inicial.

Configure as variáveis de ambiente: `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`, `JWT_SECRET` (Base64 com pelo menos 256 bits) e, opcionalmente, `JWT_EXPIRATION_MS`. Não versione segredos.

Execute os testes com `mvn test` em um ambiente com Maven e Java 25 instalados. O repositório ainda não inclui Maven Wrapper.

## Autenticação

- `POST /api/auth/register` e `POST /api/auth/login`.
- Envie o JWT nas rotas protegidas usando `Authorization: Bearer <accessToken>`.

## E-mail (Brevo)

O envio usa a interface `EmailService`. Para habilitar o SMTP do Brevo, configure `EMAIL_ENABLED=true`, `MAIL_HOST=smtp-relay.brevo.com`, `MAIL_PORT=587`, `MAIL_USERNAME`, `MAIL_PASSWORD` e `EMAIL_FROM` (remetente verificado). Configure também `FRONTEND_URL`. Sem habilitação, o envio fica desabilitado.

## Alertas e lembretes

- `GET/PUT /api/configuracoes`: período padrão, lembretes padrão, dias para considerar candidatura parada (1 a 365), frequência de e-mail, frequência de notificação móvel e dia do resumo semanal.
- O resumo de e-mail é enviado às 9h (horário de Brasília), diariamente ou no dia semanal escolhido, somente se houver candidaturas paradas ou sem status.
- Candidaturas paradas consideram os status em andamento, exceto banco de talentos, e usam a data de atualização. Candidaturas sem status são listadas independentemente da idade.
- Os lembretes de entrevistas são verificados a cada minuto e enviados quando atingem o horário configurado. Desativar e-mail nas configurações também pausa os lembretes por e-mail.
- A frequência móvel é armazenada para a futura aplicação Android; o envio por push ainda não existe.

## Plataformas

- `POST/GET /api/plataformas`, `PUT /api/plataformas/{id}`. Use `GET /api/plataformas?incluirOcultas=true` para consultar também as ocultas.
- `PATCH /api/plataformas/{id}/ocultar` e `/restaurar`.
- `DELETE /api/plataformas/{id}?estrategia=MANTER_CANDIDATURAS`; estratégias: `OCULTAR_CANDIDATURAS` e `EXCLUIR_CANDIDATURAS`.

## Entrevistas e contatos

- `/api/candidaturas/{id}/entrevistas`: criar, listar, editar, excluir e gerenciar lembretes.
- `/api/candidaturas/{id}/contatos`: listar, vincular, sugerir, editar e desvincular contatos.

## Painel e candidaturas

- `GET /api/painel`: totais por status, entrevistas realizadas e candidaturas em andamento.
- `/api/candidaturas`: CRUD, filtros por status, plataforma e período, histórico de status, ocultação e atualização da data de verificação.

Todas as operações são limitadas aos dados da usuária autenticada.
