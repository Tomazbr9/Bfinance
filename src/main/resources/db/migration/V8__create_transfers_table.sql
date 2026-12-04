CREATE TABLE tb_transfers (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    source_account_id UUID NOT NULL,
    destination_account_id UUID NOT NULL,
    amount NUMERIC(15, 2) NOT NULL,
    transfer_date DATE NOT NULL,
    description VARCHAR(255),

    CONSTRAINT ck_transfer_positive_amount
        CHECK (amount > 0),

    CONSTRAINT ck_transfer_distinct_accounts
        CHECK (source_account_id <> destination_account_id),

    CONSTRAINT fk_transfer_user
        FOREIGN KEY (user_id)
        REFERENCES tb_users(id),

    CONSTRAINT fk_transfer_source_user
        FOREIGN KEY (user_id, source_account_id)
        REFERENCES tb_accounts(user_id, id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_transfer_destination_user
        FOREIGN KEY (user_id, destination_account_id)
        REFERENCES tb_accounts(user_id, id)
        ON DELETE RESTRICT
);

CREATE INDEX idx_transfers_user_date
    ON tb_transfers(user_id, transfer_date DESC, id DESC);

CREATE INDEX idx_transfers_source_date
    ON tb_transfers(source_account_id, transfer_date);

CREATE INDEX idx_transfers_destination_date
    ON tb_transfers(destination_account_id, transfer_date);
