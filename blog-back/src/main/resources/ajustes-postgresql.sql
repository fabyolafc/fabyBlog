-- A foto agora pode ser uma imagem enviada pelo usuário (data URL), que não cabe em varchar(255).
-- O ddl-auto=update não altera o tipo de colunas existentes. Pode rodar mais de uma vez sem efeito.
ALTER TABLE tb_usuarios ALTER COLUMN foto SET DATA TYPE text;

-- O texto das postagens passou de 1.000 para 20.000 caracteres.
ALTER TABLE tb_postagens ALTER COLUMN texto SET DATA TYPE text;
