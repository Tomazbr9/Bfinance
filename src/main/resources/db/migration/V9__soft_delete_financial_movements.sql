ALTER TABLE tb_transactions
    ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE tb_transfers
    ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;

CREATE INDEX idx_transactions_active_account_date
    ON tb_transactions(user_id, account_id, transaction_date)
    WHERE deleted = FALSE;

CREATE INDEX idx_transfers_active_source_date
    ON tb_transfers(user_id, source_account_id, transfer_date)
    WHERE deleted = FALSE;

CREATE INDEX idx_transfers_active_destination_date
    ON tb_transfers(user_id, destination_account_id, transfer_date)
    WHERE deleted = FALSE;
