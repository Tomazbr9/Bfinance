package com.tomazbr9.bfinance.transactions.application.exception;

public class AccountBalanceAccountNotFoundException extends RuntimeException {

    public AccountBalanceAccountNotFoundException() {
        super("Conta não encontrada");
    }
}
