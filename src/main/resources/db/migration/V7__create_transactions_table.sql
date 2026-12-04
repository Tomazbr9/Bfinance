ALTER TABLE tb_accounts ADD CONSTRAINT uq_account_user_id UNIQUE (user_id, id);
ALTER TABLE tb_categories ADD CONSTRAINT uq_category_user_id UNIQUE (user_id, id);
CREATE TABLE tb_transactions (
 id UUID PRIMARY KEY,
 user_id UUID NOT NULL,
 account_id UUID NOT NULL,
 category_id UUID NOT NULL,
 description VARCHAR(255) NOT NULL,
 amount NUMERIC(15,2) NOT NULL,
 transaction_date DATE NOT NULL,
 type VARCHAR(10) NOT NULL,
 CONSTRAINT ck_transaction_positive CHECK (amount > 0),
 CONSTRAINT ck_transaction_type CHECK (type IN ('INCOME','EXPENSE')),
 CONSTRAINT fk_transaction_user FOREIGN KEY (user_id) REFERENCES tb_users(id),
 CONSTRAINT fk_transaction_account_user FOREIGN KEY (user_id,account_id) REFERENCES tb_accounts(user_id,id) ON DELETE RESTRICT,
 CONSTRAINT fk_transaction_category_user FOREIGN KEY (user_id,category_id) REFERENCES tb_categories(user_id,id) ON DELETE RESTRICT
);
CREATE INDEX idx_transaction_user_date ON tb_transactions(user_id,transaction_date DESC,id DESC);
CREATE INDEX idx_transaction_account_date ON tb_transactions(account_id,transaction_date);
CREATE INDEX idx_transaction_category ON tb_transactions(category_id);
