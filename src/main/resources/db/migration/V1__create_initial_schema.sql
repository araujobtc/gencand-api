-- V1: estrutura inicial do GenCand.
-- UUIDv7 é gerado pelo PostgreSQL 18+ e pela aplicação via Hibernate.
create table usuario (
 id uuid primary key default uuidv7(),
 email varchar(254) not null,
 email_pendente varchar(254),
 senha_hash varchar(100) not null,
 email_confirmado boolean not null default false,
 periodo_padrao varchar(20) not null default 'SEMESTRE',
 dias_para_parada integer not null default 7,
 freq_email varchar(20) not null default 'SEMANAL',
 freq_celular varchar(20) not null default 'DIARIA',
 dia_semana_resumo varchar(20) not null default 'SEGUNDA',
 constraint ck_usuario_periodo check (periodo_padrao in ('MES','SEMESTRE','ANO')),
 constraint ck_usuario_dias check (dias_para_parada >= 1),
 constraint ck_usuario_freq_email check (freq_email in ('DIARIA','SEMANAL','DESATIVADA')),
 constraint ck_usuario_freq_celular check (freq_celular in ('DIARIA','SEMANAL','DESATIVADA')),
 constraint ck_usuario_dia_semana check (dia_semana_resumo in ('SEGUNDA','TERCA','QUARTA','QUINTA','SEXTA','SABADO','DOMINGO'))
);
create unique index ux_usuario_email on usuario (lower(email));

create table plataforma (
 id uuid primary key default uuidv7(),
 usuario_id uuid not null references usuario(id) on delete cascade,
 nome varchar(120) not null,
 dominio varchar(255),
 observacao text,
 oculta boolean not null default false
);
create unique index ux_plataforma_usuario_nome on plataforma (usuario_id, lower(nome));

create table candidatura (
 id uuid primary key default uuidv7(),
 usuario_id uuid not null references usuario(id) on delete cascade,
 plataforma_id uuid references plataforma(id) on delete set null,
 titulo varchar(255) not null,
 empresa varchar(255) not null,
 link text,
 data_candidatura date not null default current_date,
 data_atualizacao timestamptz not null default now(),
 status varchar(40),
 etapa_reprovacao varchar(120),
 observacao text,
 oculta boolean not null default false,
 constraint ck_candidatura_status check (status is null or status in (
 'BANCO_DE_TALENTOS','CANDIDATADA','ATIVIDADE_PENDENTE','ATIVIDADE_REALIZADA',
 'ENTREVISTADA','AGUARDANDO_RESULTADO','PASSEI','NAO_PASSEI','VAGA_ENCERRADA','SUMIU','DESISTI'))
);
create index ix_candidatura_usuario_data on candidatura (usuario_id, data_candidatura desc);
create index ix_candidatura_usuario_status on candidatura (usuario_id, status);
create index ix_candidatura_plataforma on candidatura (plataforma_id);

create table historico_status (
 id uuid primary key default uuidv7(),
 candidatura_id uuid not null references candidatura(id) on delete cascade,
 status_anterior varchar(40),
 status_novo varchar(40) not null,
 alterado_em timestamptz not null default now()
);
create index ix_historico_candidatura on historico_status (candidatura_id, alterado_em desc);

create table entrevista (
 id uuid primary key default uuidv7(),
 candidatura_id uuid not null references candidatura(id) on delete cascade,
 tipo varchar(80) not null,
 data_hora timestamptz not null,
 plataforma_chamada varchar(120),
 link_chamada text
);
create index ix_entrevista_candidatura on entrevista (candidatura_id, data_hora);

create table lembrete_entrevista (
 id uuid primary key default uuidv7(),
 entrevista_id uuid not null references entrevista(id) on delete cascade,
 minutos_antes integer not null check (minutos_antes > 0),
 enviado boolean not null default false,
 constraint ux_lembrete_entrevista_minutos unique (entrevista_id, minutos_antes)
);

create table contato (
 id uuid primary key default uuidv7(),
 usuario_id uuid not null references usuario(id) on delete cascade,
 nome varchar(180) not null,
 cargo varchar(120),
 email varchar(254),
 telefone varchar(40),
 linkedin text
);
create index ix_contato_usuario_nome on contato (usuario_id, lower(nome));

create table candidatura_contato (
 id uuid primary key default uuidv7(),
 candidatura_id uuid not null references candidatura(id) on delete cascade,
 contato_id uuid not null references contato(id) on delete cascade,
 observacao text,
 constraint ux_candidatura_contato unique (candidatura_id, contato_id)
);

create table curriculo (
 id uuid primary key default uuidv7(),
 usuario_id uuid not null references usuario(id) on delete cascade,
 nome varchar(180) not null,
 principal boolean not null default false,
 arquivo bytea not null
);
create unique index ux_curriculo_principal on curriculo (usuario_id) where principal;

create table token_usuario (
 id uuid primary key default uuidv7(),
 usuario_id uuid not null references usuario(id) on delete cascade,
 tipo varchar(30) not null check (tipo in ('RECUPERAR_SENHA','CONFIRMAR_EMAIL')),
 token_hash varchar(128) not null unique,
 expira_em timestamptz not null,
 usado boolean not null default false
);
create index ix_token_usuario_tipo on token_usuario (usuario_id, tipo);
