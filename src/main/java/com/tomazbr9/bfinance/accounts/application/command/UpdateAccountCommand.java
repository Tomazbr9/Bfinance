package com.tomazbr9.bfinance.accounts.application.command;

import java.math.BigDecimal;

public record UpdateAccountCommand(String name, BigDecimal initialBalance) {
}
