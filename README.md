# GenCand API

API do Organizador de Candidaturas, construída com Java, Spring Boot e PostgreSQL.

## Configuração local

Requisitos: Java 25 e PostgreSQL compatível com a função `uuidv7()` usada pela migration inicial.

Configure as variáveis de ambiente: `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`, `JWT_SECRET` (Base64 com pelo menos 256 bits) e, opcionalmente, `JWT_EXPIRATION_MS`. Não versione segredos.

Execute os testes com `mvn test` em um ambiente com Maven e Java 25 instalados. O repositório ainda não inclui Maven Wrapper.

## Autenticação

- `POST /api/auth/register` e `POST /api/auth/login`.
- Envie o JWT nas rotas protegidas usando `Authorization: Bearer <accessToken>`.

## Plataformas

- `POST/GET /api/plataformas`, `PUT /api/plataformas/{id}`. Use `GET /api/plataformas?incluirOcultas=true` para consultar também as ocultas e restaurá-las.
- `PATCH /api/plataformas/{id}/ocultar` e `/restaurar`.
- `DELETE /api/plataformas/{id}?estrategia=MANTER_CANDIDATURAS`; estratégias: `OCULTAR_CANDIDATURAS` e `EXCLUIR_CANDIDATURAS`.
- Ao salvar candidatura sem `plataformaId`, o domínio do link identifica ou cria a plataforma.

## Entrevistas

- `POST/GET /api/candidaturas/{id}/entrevistas`.
- `PUT/DELETE /api/candidaturas/{id}/entrevistas/{entrevistaId}`.
- Tipos: `RH`, `TECNICA`, `GESTOR`, `GRUPO`, `FINAL`, `OUTRA` (com `tipoDetalhe`).
- Plataformas: `TEAMS`, `MEET`, `ZOOM`, `TELEFONE`, `OUTRA` (com `plataformaDetalhe`); link e endereço são opcionais.
- A criação altera o status da candidatura para `ENTREVISTADA` e registra o histórico.
- Cada entrevista recebe os lembretes padrão do usuário (inicialmente 1440 minutos, um dia, antes). Use `POST/DELETE /api/candidaturas/{id}/entrevistas/{entrevistaId}/lembretes` para gerenciar lembretes individuais.
- `PUT /api/configuracoes` aceita `lembretesEntrevistaMinutos`, por exemplo `[10080, 2880, 120]`. Cada valor deve estar entre 1 minuto e 30 dias.
- Nesta etapa os lembretes são cadastrados e gerenciados; o disparo automático por e-mail/notificação depende da implementação do serviço de notificações.

## Contatos

- `GET/POST /api/candidaturas/{id}/contatos`: lista e vincula um contato novo ou existente.
- `GET /api/candidaturas/{id}/contatos/sugestoes?q=nome`: sugere contatos já cadastrados pela usuária.
- `PUT/DELETE /api/candidaturas/{id}/contatos/{contatoId}`: atualiza os dados da pessoa e a observação daquela candidatura, ou remove somente o vínculo.
- Uma pessoa é reutilizada entre candidaturas; quando o e-mail já existe para a usuária, o cadastro reaproveita esse contato. A observação pertence ao vínculo, não à pessoa.

## Configurações, painel e candidaturas

- `GET/PUT /api/configuracoes`: período padrão (`MES`, `SEMESTRE`, `ANO`) e lembretes padrão de entrevistas.
- `GET /api/painel`: totais por status, entrevistas realizadas e candidaturas em andamento.
- `/api/candidaturas`: CRUD, filtros por status, plataforma e período, histórico de status, ocultação e atualização da data de verificação.

Todas as operações são limitadas aos dados da usuária autenticada.
