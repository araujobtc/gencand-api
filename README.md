# GenCand API

API do Organizador de Candidaturas, construída com Java, Spring Boot e PostgreSQL.

## Configuração local

Requisitos: Java 25 e PostgreSQL compatível com a função `uuidv7()` usada pela migration inicial.

Configure `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`, `JWT_SECRET` (Base64 com pelo menos 256 bits), `EMAIL_ENABLED=true`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `EMAIL_FROM` e `FRONTEND_URL`. Não versione segredos. Origens extras do front-end podem ser informadas em `CORS_ALLOWED_ORIGINS`, separadas por vírgula.

Execute os testes com `mvn test` em um ambiente com Maven e Java 25 instalados. O repositório ainda não inclui Maven Wrapper.

## Cadastro, confirmação, autenticação e recuperação

- `POST /api/auth/register`: cria a conta e envia o link de confirmação.
- `POST /api/auth/confirm-email`: confirma o e-mail com token de uso único, válido por 24 horas.
- `POST /api/auth/resend-confirmation`: reenvia a confirmação sem revelar se existe conta pendente.
- `POST /api/auth/login`: só emite JWT após a confirmação. Cinco falhas para a mesma conta em uma janela de 15 minutos bloqueiam novas tentativas para a conta por 15 minutos; 20 falhas do mesmo IP na janela também bloqueiam esse IP. O controle persiste no PostgreSQL e guarda somente hashes das chaves de conta/IP.
- `POST /api/auth/forgot-password`: solicita recuperação sem revelar se o e-mail está cadastrado.
- `POST /api/auth/reset-password`: recebe token e nova senha; o link expira em 15 minutos e é de uso único. A redefinição incrementa a versão de sessão do usuário e invalida os JWTs anteriores.
- Tokens de confirmação e recuperação são armazenados somente como hash SHA-256. Há limites de envio por IP e conta.

## Currículos

- `GET /api/curriculos`: lista os currículos da usuária autenticada.
- `POST /api/curriculos`: envia multipart/form-data com `nome` e `arquivo`; aceita PDF de até 5 MB.
- `GET /api/curriculos/{id}/download`: baixa o arquivo.
- `PUT /api/curriculos/{id}/principal`: define o currículo principal.
- `DELETE /api/curriculos/{id}`: exclui o currículo.
- Os arquivos ficam na tabela `curriculo` (bytea), e cada operação verifica a propriedade do registro.

## Documentação, erros e CORS

- Swagger UI: `/swagger-ui.html`; OpenAPI JSON: `/v3/api-docs`.
- A documentação inclui autenticação JWT Bearer para testar os endpoints protegidos.
- Erros de validação, conflito e falhas inesperadas seguem um formato JSON consistente.
- A origem de `FRONTEND_URL` é permitida por padrão; configure origens adicionais em `CORS_ALLOWED_ORIGINS`.

## E-mail (Brevo)

O envio usa a interface `EmailService`. Configure `EMAIL_ENABLED=true`, `MAIL_HOST=smtp-relay.brevo.com`, `MAIL_PORT=587`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `EMAIL_FROM` (remetente verificado) e `FRONTEND_URL`. Sem habilitação, os envios são ignorados e novas contas permanecem sem confirmação.

## Alertas e lembretes

- `GET/PUT /api/configuracoes`: período padrão, lembretes padrão, dias para considerar candidatura parada, frequência de e-mail, frequência móvel e dia do resumo semanal.
- O resumo é enviado às 9h (horário de Brasília), diariamente ou no dia semanal escolhido, somente se houver candidaturas paradas ou sem status.
- Candidaturas paradas consideram status em andamento, exceto banco de talentos, e usam a data de atualização. Candidaturas sem status são listadas independentemente da idade.
- Lembretes de entrevistas são verificados a cada minuto. Desativar e-mail nas configurações também pausa os lembretes por e-mail.
- A frequência móvel fica armazenada para o futuro app Android; push ainda não está implementado.

## Plataformas, entrevistas e contatos

- `/api/plataformas`: cadastro, edição, ocultação, restauração, exclusão e reconhecimento de domínio.
- `/api/candidaturas/{id}/entrevistas`: entrevistas e lembretes.
- `/api/candidaturas/{id}/contatos`: contatos por candidatura.

## Painel e candidaturas

- `GET /api/painel`: totais por status, entrevistas realizadas e candidaturas em andamento.
- `/api/candidaturas`: CRUD, filtros, histórico de status, ocultação e atualização da data de verificação.

Todas as operações autenticadas são limitadas aos dados da usuária.
