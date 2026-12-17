-- A foto agora pode ser uma imagem enviada pelo usuário (data URL), que não cabe em varchar(255).
ALTER TABLE tb_usuarios MODIFY COLUMN foto TEXT;
