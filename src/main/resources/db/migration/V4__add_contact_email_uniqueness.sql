create unique index ux_contato_usuario_email
    on contato (usuario_id, lower(email))
    where email is not null;
