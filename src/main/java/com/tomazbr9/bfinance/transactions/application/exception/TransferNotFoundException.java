package com.tomazbr9.bfinance.transactions.application.exception;

public class TransferNotFoundException extends RuntimeException {

    public TransferNotFoundException() {
        super("Transferência não encontrada");
    }
}
