CREATE TABLE tb_categories (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    name VARCHAR(50) NOT NULL,
    icon_url TEXT NOT NULL,
    parent_id UUID NOT NULL,

    CONSTRAINT fk_category_user
     FOREIGN KEY (user_id)
      REFERENCES tb_users(id)
);

