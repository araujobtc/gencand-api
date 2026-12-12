# GenCand API

API do Organizador de Candidaturas, construída com Java, Spring Boot e PostgreSQL.

## Configuração local

Requisitos: Java 25 e PostgreSQL compatível com a função `uuidv7()` usada pela migration inicial.

Configure `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`, `JWT_SECRET` (Base64 com pelo menos 256 bits), `EMAIL_ENABLED=true`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `EMAIL_FROM` e `FRONTEND_URL`. Não versione segredos.

Execute os testes com `mvn test` em um ambiente com Maven e Java 25 instalados. O repositório ainda não inclui Maven Wrapper.

## Cadastro, confirmação e autenticação

- `POST /api/auth/register`: cria a conta e envia o link de confirmação.
- `POST /api/auth/confirm-email`: recebe `{"token":"..."}` e confirma o endereço.
- `POST /api/auth/resend-confirmation`: recebe `{"email":"..."}`; a resposta não revela se existe uma conta pendente.
- `POST /api/auth/login`: só emite JWT após a confirmação do e-mail.
- Os links de confirmação expiram em 24 horas, são de uso único e guardam somente o hash SHA-256 do token no banco.
- Limites de envio: até 5 mensagens por IP e 3 por conta em uma janela de uma hora. A migration marca as contas anteriores à exigência como confirmadas.

## E-mail (Brevo)

O envio usa a interface `EmailService`. Configure `EMAIL_ENABLED=true`, `MAIL_HOST=smtp-relay.brevo.com`, `MAIL_PORT=587`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `EMAIL_FROM` (remetente verificado) e `FRONTEND_URL`. Sem habilitação, os envios são ignorados e novas contas permanecem sem confirmação.

## Alertas e lembretes

- `GET/PUT /api/configuracoes`: período padrão, lembretes padrão, dias para considerar candidatura parada (1 a 365), frequência de e-mail, frequência móvel e dia do resumo semanal.
- O resumo é enviado às 9h (horário de Brasília), diariamente ou no dia semanal escolhido, somente se houver candidaturas paradas ou sem status.
- Candidaturas paradas consideram status em andamento, exceto banco de talentos, e usam a data de atualização. Candidaturas sem status são listadas independentemente da idade.
- Lembretes de entrevistas são verificados a cada minuto. Desativar e-mail nas configurações também pausa os lembretes por e-mail.
- A frequência móvel fica armazenada para o futuro app Android; push ainda não está implementado.

## Plataformas, entrevistas e contatos

- `/api/plataformas`: cadastro, edição, ocultação, restauração, exclusão e reconhecimento de domínio.
- `/api/candidaturas/{id}/entrevistas`: criar, listar, editar, excluir e gerenciar lembretes.
- `/api/candidaturas/{id}/contatos`: listar, vincular, sugerir, editar e desvincular contatos.

## Painel e candidaturas

- `GET /api/painel`: totais por status, entrevistas realizadas e candidaturas em andamento.
- `/api/candidaturas`: CRUD, filtros por status, plataforma e período, histórico de status, ocultação e atualização da data de verificação.

Todas as operações são limitadas aos dados da usuária autenticada.
