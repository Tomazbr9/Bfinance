-- Impede subcategorias órfãs e exclusão física do pai enquanto houver filhas.
-- Dados históricos com parent_id inválido devem ser corrigidos antes de aplicar a migration.
ALTER TABLE tb_categories
ADD CONSTRAINT fk_category_parent
FOREIGN KEY (parent_id) REFERENCES tb_categories(id);
