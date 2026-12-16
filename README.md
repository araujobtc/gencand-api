# GenCand API

API do Organizador de Candidaturas, construída com Java 25, Spring Boot e PostgreSQL 18.

## Ambiente local

1. Copie `.env.example` para `.env` e preencha `JWT_SECRET` com uma chave Base64 de pelo menos 32 bytes (por exemplo, `openssl rand -base64 32`).
2. Inicie o PostgreSQL 18 com `docker compose up -d`.
3. Configure as variáveis de ambiente do arquivo no terminal ou na configuração da IDE.
4. Execute `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).

O backend exige `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD` e `JWT_SECRET`; não há fallback silencioso para localhost.

## Banco e migrations

As migrations V1 a V4 preservam exatamente os arquivos e checksums da linha anterior do backend. As migrations novas começam em V5. O Flyway está configurado com baseline para bancos existentes que ainda não tenham histórico; em banco com `flyway_schema_history`, as migrations anteriores precisam corresponder exatamente aos arquivos versionados.

- V5 adiciona somente `ip_origem`; `criado_em` já existe desde a V2 legada.
- V6 adiciona controle persistente de tentativas de login e versão de sessão.
- V7 permite o token de alteração de e-mail.
- V8 restaura os campos de link de plataforma, detalhes/endereço de entrevista, lembretes padrão e índice único de e-mail dos contatos.

Contas existentes não são marcadas automaticamente como confirmadas. **Antes de apontar para o Neon, faça backup e confira `flyway_schema_history`.** Não apague nem altere o histórico de produção manualmente.

## Configuração de e-mail

O envio usa a API HTTP do Brevo, não SMTP. Configure `EMAIL_ENABLED=true`, `BREVO_API_KEY` e `EMAIL_FROM` com um remetente verificado. O envio é disparado de forma assíncrona após o commit da transação. Se estiver desabilitado, o provedor registra que o envio foi ignorado.

## Autenticação e endpoints

- Cadastro, login, confirmação e recuperação de senha ficam em `/api/auth`.
- `POST /api/auth/change-email` solicita alteração de e-mail; a alteração só ocorre após confirmação do link enviado ao novo endereço.
- A API responde 401 quando não há autenticação válida e 403 para usuário autenticado sem permissão.
- O health check é `/actuator/health`.
- Swagger UI e OpenAPI ficam disponíveis em desenvolvimento/homologação e são desabilitados no perfil `production`.
- Os endpoints anteriores de histórico, verificação de candidatura, currículo principal, observação de contato e consulta individual de plataforma foram mantidos como aliases de compatibilidade.

## Testes e CI

Execute `./mvnw verify`. A CI roda em pushes e pull requests para `feature/bootstrap-backend` e `main`, com PostgreSQL 18. O teste de contexto inicia a aplicação, aplica as migrations e valida o schema com `ddl-auto=validate`.

## Deploy

No Render, configure as variáveis de banco, JWT e Brevo no ambiente do serviço. Use `SPRING_PROFILES_ACTIVE=production` para desabilitar a documentação pública. Configure o health check do serviço para `/actuator/health`.
