ALTER TABLE token_usuario
    DROP CONSTRAINT IF EXISTS token_usuario_tipo_check;

ALTER TABLE token_usuario
    DROP CONSTRAINT IF EXISTS ck_token_tipo;

ALTER TABLE token_usuario
    ADD CONSTRAINT ck_token_usuario_tipo
    CHECK (tipo IN ('RECUPERAR_SENHA', 'CONFIRMAR_EMAIL', 'ALTERAR_EMAIL'));
