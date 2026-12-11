alter table entrevista
    add column tipo_detalhe varchar(120),
    add column plataforma_detalhe varchar(120),
    add column endereco text;

alter table usuario
    add column lembretes_entrevista_padrao varchar(500) not null default '1440';
