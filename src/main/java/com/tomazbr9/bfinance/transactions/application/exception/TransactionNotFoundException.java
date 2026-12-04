package com.tomazbr9.bfinance.transactions.application.exception;
public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException() {
        super("Transação não encontrada");
    }
}
