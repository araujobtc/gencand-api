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

- `POST /api/plataformas`: cadastra nome, domínio, link e observação.
- `GET /api/plataformas`: lista as plataformas não ocultas da usuária autenticada.
- `PUT /api/plataformas/{id}`: edita nome, domínio, link e observação.
- `PATCH /api/plataformas/{id}/ocultar` e `PATCH /api/plataformas/{id}/restaurar`: oculta ou restaura uma plataforma.
- `DELETE /api/plataformas/{id}?estrategia=MANTER_CANDIDATURAS`: exclui a plataforma e mantém as candidaturas, removendo apenas o vínculo.
- Estratégias alternativas: `OCULTAR_CANDIDATURAS` ou `EXCLUIR_CANDIDATURAS`.
- Ao cadastrar ou atualizar uma candidatura sem `plataformaId`, o sistema identifica o domínio do link. Gupy, LinkedIn e Indeed recebem nomes conhecidos; outros domínios criam uma plataforma com o nome derivado do host. A plataforma pode ser renomeada e ter seu domínio editado.

## Configurações

- `GET /api/configuracoes`: consulta as preferências da usuária autenticada.
- `PUT /api/configuracoes`: atualiza o período padrão do painel. Valores aceitos: `MES`, `SEMESTRE` e `ANO`.

## Painel

- `GET /api/painel`: retorna o total de candidaturas, o total de entrevistas já realizadas, o total de candidaturas em andamento e a contagem por cada um dos onze status.

## Candidaturas

- `POST /api/candidaturas`: cria uma candidatura.
- `GET /api/candidaturas`: lista candidaturas com paginação.
- `GET /api/candidaturas/{id}`: consulta uma candidatura.
- `PUT /api/candidaturas/{id}`: atualiza os dados da candidatura.
- `DELETE /api/candidaturas/{id}`: exclui definitivamente.
- `PATCH /api/candidaturas/{id}/ocultar`: oculta sem apagar.
- `PATCH /api/candidaturas/{id}/restaurar`: restaura uma candidatura oculta.
- `PATCH /api/candidaturas/{id}/status`: atualiza o status e registra o histórico.
- `PATCH /api/candidaturas/{id}/verifiquei-hoje`: atualiza somente a data da última verificação, sem alterar o status.
- `GET /api/candidaturas/{id}/historico-status`: consulta o histórico de status.

A listagem aceita os filtros opcionais `status`, `plataformaId` e período. Para o período, use `ano` isoladamente, `ano` + `semestre` (1 ou 2), ou `ano` + `mes` (1 a 12).

Todas as operações são limitadas aos dados da usuária autenticada.
