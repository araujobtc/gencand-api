# GenCand API

API do Organizador de Candidaturas, construída com Java 25, Spring Boot e PostgreSQL 18.

## Ambiente local

1. Copie `.env.example` para `.env` e preencha `JWT_SECRET` com uma chave Base64 de pelo menos 32 bytes (por exemplo, `openssl rand -base64 32`).
2. Inicie o PostgreSQL 18 com `docker compose up -d`.
3. Configure as variáveis de ambiente do arquivo no terminal ou na configuração da IDE.
4. Execute `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).

A aplicação exige `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD` e `JWT_SECRET`; não há fallback silencioso para localhost.

## Variáveis de ambiente

| Variável | Obrigatória | Finalidade / padrão |
|---|---:|---|
| `DATABASE_URL` | Sim | URL JDBC do PostgreSQL. |
| `DATABASE_USER` | Sim | Usuário do banco. |
| `DATABASE_PASSWORD` | Sim | Senha do banco. |
| `JWT_SECRET` | Sim | Segredo Base64 com pelo menos 32 bytes. Gere com `openssl rand -base64 32`. |
| `JWT_EXPIRATION_MS` | Não | Validade do JWT em milissegundos; padrão de 3.600.000 (1 hora). |
| `EMAIL_ENABLED` | Não | Habilita o envio pelo Brevo; padrão `false`. |
| `BREVO_API_KEY` | Quando e-mail habilitado | Chave da API HTTP do Brevo. |
| `EMAIL_FROM` | Quando e-mail habilitado | Endereço verificado no Brevo usado como remetente. |
| `BREVO_SENDER_NAME` | Não | Nome exibido do remetente; padrão `GenCand`. |
| `FRONTEND_URL` | Não | URL base do front-end para montar links; padrão `http://localhost:5173`. |
| `CORS_ALLOWED_ORIGINS` | Não | Origens adicionais permitidas, separadas por vírgula. |
| `BREVO_API_URL` | Não | Endpoint HTTP do Brevo; padrão `https://api.brevo.com/v3/smtp/email`. |
| `BREVO_TIMEOUT_CONNECT` | Não | Timeout de conexão; padrão de 5 segundos. |
| `BREVO_TIMEOUT_READ` | Não | Timeout de leitura; padrão de 10 segundos. |
| `PORT` | Não | Porta HTTP; padrão 8080. |
| `SPRING_PROFILES_ACTIVE` | Não | Perfil Spring ativo; use `production` no Render. |

### Renomeações em relação ao backend anterior

| Nome anterior | Nome atual | Observação |
|---|---|---|
| `BREVO_REMETENTE_EMAIL` | `EMAIL_FROM` | Endereço do remetente verificado. |
| `BREVO_REMETENTE_NOME` | `BREVO_SENDER_NAME` | Nome apresentado no remetente. |
| — | `EMAIL_ENABLED` | Nova chave explícita para habilitar/desabilitar o envio; o padrão é `false`. |

As variáveis `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`, `JWT_SECRET`, `BREVO_API_KEY` e `FRONTEND_URL` mantêm os mesmos nomes. O formato de `JWT_SECRET` ficou mais restritivo: use Base64 representando pelo menos 32 bytes, não apenas uma string com 32 caracteres.

**Atenção:** com `EMAIL_ENABLED=false`, nenhum e-mail é enviado. A API pode persistir a conta ou o token, mas a pessoa não receberá o link de confirmação, recuperação ou lembrete até o envio ser habilitado e configurado. Em homologação e produção, confira `EMAIL_ENABLED=true`, `BREVO_API_KEY` e `EMAIL_FROM`.

No Render, cadastre as variáveis em **Environment** no serviço da API. Nunca coloque chaves ou senhas no repositório. Ao trocar `JWT_SECRET`, os tokens JWT emitidos com o segredo anterior deixam de ser válidos e os usuários precisarão entrar novamente.

## Banco e migrations

As migrations V1 a V4 preservam exatamente os arquivos e checksums da linha anterior do backend. As migrations novas começam em V5. O Flyway está configurado com baseline para bancos existentes que ainda não tenham histórico; em banco com `flyway_schema_history`, as migrations anteriores precisam corresponder exatamente aos arquivos versionados.

- V5 adiciona somente `ip_origem`; `criado_em` já existe desde a V2 legada.
- V6 adiciona controle persistente de tentativas de login e versão de sessão.
- V7 permite o token de alteração de e-mail.
- V8 restaura os campos de link de plataforma, detalhes/endereço de entrevista, lembretes padrão e índice único de e-mail dos contatos.

Contas existentes não são marcadas automaticamente como confirmadas. **Antes de apontar para o Neon, faça backup e confira `flyway_schema_history`.** Não apague nem altere o histórico de produção manualmente.

## Configuração de e-mail

O envio usa a API HTTP do Brevo, não SMTP. Configure `EMAIL_ENABLED=true`, `BREVO_API_KEY` e `EMAIL_FROM` com um remetente verificado. O envio é disparado de forma assíncrona após o commit da transação. Se estiver desabilitado, o provedor de e-mail não envia mensagens.

## Cadastro, confirmação e recuperação de senha

- O cadastro responde sempre com HTTP 202 e uma mensagem genérica, sem informar se o endereço já possui conta.
- Se o endereço ainda não estiver cadastrado, a conta é criada e o link de confirmação é enviado após o commit.
- Se a conta já existir e ainda não estiver confirmada, a API solicita o reenvio do link, respeitando os limites por IP e por usuário.
- Se a conta já estiver confirmada, a API não envia outro link. A resposta externa continua igual nos três casos.
- O login só é permitido depois da confirmação do endereço de e-mail.
- Os tokens de confirmação são armazenados somente como hash, expiram em 24 horas e podem ser solicitados novamente.
- São permitidos até três envios por usuário em uma janela de uma hora, além do limite por IP.
- A recuperação de senha usa os endpoints `POST /api/auth/forgot-password` e `POST /api/auth/reset-password`. A solicitação tem resposta genérica, o token expira em uma hora e é de uso único.
- O link de recuperação enviado ao endereço de e-mail também confirma a posse do endereço. Isso permite que o titular recupere uma conta criada por outra pessoa com seu e-mail, sem que o cadastro inicial revele a existência da conta.
- Os e-mails são enviados de forma assíncrona após o commit. Falhas no Brevo não desfazem a gravação da conta ou do token.
- Os logs de envio não registram destinatário, token ou conteúdo da resposta do provedor.

## Autenticação e endpoints

- Cadastro, login, confirmação e recuperação de senha ficam em `/api/auth`.
- `POST /api/auth/change-email` solicita alteração de e-mail; a alteração só ocorre após confirmação do link enviado ao novo endereço.
- A API responde 401 quando não há autenticação válida e 403 para usuário autenticado sem permissão.
- O health check é `/actuator/health`.
- Swagger UI e OpenAPI ficam disponíveis em desenvolvimento/homologação e são desabilitados no perfil `production`.
- Os endpoints anteriores de histórico, verificação de candidatura, currículo principal, observação de contato e consulta individual de plataforma foram mantidos como aliases de compatibilidade.

## Testes e CI

Execute `./mvnw verify`. A CI roda em pushes e pull requests para `feature/bootstrap-backend` e `main`, com PostgreSQL 18. Os testes unitários cobrem o fluxo de cadastro, resposta genérica, tratamento de multipart incompleto e um caso de isolamento de currículo. O teste de contexto inicia a aplicação, aplica as migrations e valida o schema com `ddl-auto=validate`.

## Deploy

No Render, configure as variáveis de banco, JWT e Brevo no ambiente do serviço. Use `SPRING_PROFILES_ACTIVE=production` para desabilitar a documentação pública. Configure o health check do serviço para `/actuator/health`.
