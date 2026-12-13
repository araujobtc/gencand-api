ALTER TABLE usuario
    ADD COLUMN versao_token integer NOT NULL DEFAULT 0,
    ADD CONSTRAINT ck_usuario_versao_token CHECK (versao_token >= 0);

CREATE TABLE tentativa_login (
    chave varchar(64) PRIMARY KEY,
    tentativas integer NOT NULL DEFAULT 0 CHECK (tentativas >= 0),
    inicio_janela timestamptz NOT NULL DEFAULT now(),
    bloqueado_ate timestamptz
);

CREATE INDEX ix_tentativa_login_bloqueio ON tentativa_login (bloqueado_ate)
    WHERE bloqueado_ate IS NOT NULL;
