-- Nomes únicos por usuário e por categoria pai, ignorando maiúsculas e espaços nas pontas.
-- Índices parciais tratam corretamente parent_id NULL (categorias principais).
CREATE UNIQUE INDEX uq_categories_root_user_name
ON tb_categories (user_id, lower(btrim(name)))
WHERE parent_id IS NULL;

CREATE UNIQUE INDEX uq_categories_child_user_parent_name
ON tb_categories (user_id, parent_id, lower(btrim(name)))
WHERE parent_id IS NOT NULL;
