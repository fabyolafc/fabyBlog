-- A foto agora pode ser uma imagem enviada pelo usuário (data URL), que não cabe em varchar(255).
-- O ddl-auto=update não altera o tipo de colunas existentes. Pode rodar mais de uma vez sem efeito.
ALTER TABLE tb_usuarios ALTER COLUMN foto SET DATA TYPE text;
