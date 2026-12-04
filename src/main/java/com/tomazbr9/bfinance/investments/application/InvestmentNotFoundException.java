package com.tomazbr9.bfinance.investments.application;

public class InvestmentNotFoundException extends RuntimeException {

    public InvestmentNotFoundException() {
        super("Investimento não encontrado");
    }
}
