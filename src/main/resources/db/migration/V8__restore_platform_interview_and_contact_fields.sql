-- Complementa o schema legado com campos introduzidos após a V1 original.
ALTER TABLE plataforma
    ADD COLUMN IF NOT EXISTS link varchar(2048);

ALTER TABLE entrevista
    ADD COLUMN IF NOT EXISTS tipo_detalhe varchar(120),
    ADD COLUMN IF NOT EXISTS plataforma_detalhe varchar(120),
    ADD COLUMN IF NOT EXISTS endereco text;

ALTER TABLE usuario
    ADD COLUMN IF NOT EXISTS lembretes_entrevista_padrao varchar(500) NOT NULL DEFAULT '1440';

CREATE INDEX IF NOT EXISTS ix_candidatura_usuario_atualizacao
    ON candidatura (usuario_id, data_atualizacao);

CREATE UNIQUE INDEX IF NOT EXISTS ux_contato_usuario_email
    ON contato (usuario_id, lower(email))
    WHERE email IS NOT NULL;
