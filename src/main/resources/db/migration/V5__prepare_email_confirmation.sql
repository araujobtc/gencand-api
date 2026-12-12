alter table token_usuario
    add column ip_origem varchar(64),
    add column criado_em timestamptz not null default now();

create index ix_token_usuario_ip_data
    on token_usuario (ip_origem, criado_em desc);

create index ix_token_usuario_usuario_tipo_data
    on token_usuario (usuario_id, tipo, criado_em desc);

-- Contas existentes foram criadas antes da exigência de confirmação.
update usuario set email_confirmado = true where email_confirmado = false;
