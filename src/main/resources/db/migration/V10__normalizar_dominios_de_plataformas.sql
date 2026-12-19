-- Normaliza registros legados que armazenavam URLs completas no campo dominio.
-- Mantém somente o host, removendo protocolo, www, caminho, query e fragmento.
UPDATE plataforma
SET dominio = regexp_replace(
    regexp_replace(
        lower(btrim(dominio)),
        '^(https?://)?(www\.)?([^/?#]+).*$',
        '\3'
    ),
    '\.$',
    ''
)
WHERE dominio IS NOT NULL
  AND btrim(dominio) <> '';

-- Mantém o mesmo reconhecimento de domínios conhecidos usado pela aplicação.
UPDATE plataforma
SET dominio = 'linkedin.com'
WHERE dominio = 'linkedin.com'
   OR dominio LIKE '%.linkedin.com';

UPDATE plataforma
SET dominio = 'gupy.io'
WHERE dominio = 'gupy.io'
   OR dominio LIKE '%.gupy.io';

UPDATE plataforma
SET dominio = 'indeed.com'
WHERE dominio = 'indeed.com'
   OR dominio LIKE '%.indeed.com';
