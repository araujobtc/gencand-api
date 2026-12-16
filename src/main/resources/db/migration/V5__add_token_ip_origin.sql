-- O V2 legado já adiciona criado_em. Esta migration acrescenta apenas o IP de origem.
ALTER TABLE token_usuario
    ADD COLUMN ip_origem varchar(64);

CREATE INDEX ix_token_usuario_ip_data
    ON token_usuario (ip_origem, criado_em DESC);

CREATE INDEX ix_token_usuario_usuario_tipo_data
    ON token_usuario (usuario_id, tipo, criado_em DESC);
