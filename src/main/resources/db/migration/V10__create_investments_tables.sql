CREATE TABLE tb_investments (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES tb_users(id),
    name VARCHAR(100) NOT NULL,
    initial_amount NUMERIC(15, 2) NOT NULL DEFAULT 0,

    CONSTRAINT ck_investment_initial_amount CHECK (initial_amount >= 0),
    CONSTRAINT uq_investment_user_id UNIQUE (user_id, id)
);

CREATE TABLE tb_investment_movements (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES tb_users(id),
    investment_id UUID NOT NULL,
    account_id UUID NOT NULL,
    type VARCHAR(20) NOT NULL,
    amount NUMERIC(15, 2) NOT NULL,
    movement_date DATE NOT NULL,

    CONSTRAINT ck_investment_movement_amount CHECK (amount > 0),
    CONSTRAINT ck_investment_movement_type
        CHECK (type IN ('APPLICATION', 'REDEMPTION')),

    CONSTRAINT fk_investment_movement_owner
        FOREIGN KEY (user_id, investment_id)
        REFERENCES tb_investments(user_id, id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_investment_movement_account_owner
        FOREIGN KEY (user_id, account_id)
        REFERENCES tb_accounts(user_id, id)
        ON DELETE RESTRICT
);

CREATE INDEX idx_investment_owner
    ON tb_investments(user_id, name);

CREATE INDEX idx_investment_movement_investment_date
    ON tb_investment_movements(user_id, investment_id, movement_date);

CREATE INDEX idx_investment_movement_account_date
    ON tb_investment_movements(user_id, account_id, movement_date);
