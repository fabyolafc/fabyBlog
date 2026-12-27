-- A foto agora pode ser uma imagem enviada pelo usuário (data URL), que não cabe em varchar(255).
ALTER TABLE tb_usuarios MODIFY COLUMN foto TEXT;

-- O texto das postagens passou de 1.000 para 20.000 caracteres.
ALTER TABLE tb_postagens MODIFY COLUMN texto TEXT;
