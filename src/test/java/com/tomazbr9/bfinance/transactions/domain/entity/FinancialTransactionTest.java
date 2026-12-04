package com.tomazbr9.bfinance.transactions.domain.entity;
import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
class FinancialTransactionTest {
    private final UUID user = UUID.randomUUID(), account = UUID.randomUUID(), category = UUID.randomUUID();
    @Test
    void acceptsIncomeAndFutureExpense() {
        var date = LocalDate.of(2027, 1, 1);
        var t = FinancialTransaction.create(user, account, category, " Salário ", new BigDecimal("2000"), date, TransactionType.INCOME);
        assertEquals("Salário", t.getDescription());
        assertEquals(new BigDecimal("2000.00"), t.getAmount());
        assertEquals(date, t.getDate());
        assertEquals(TransactionType.EXPENSE, FinancialTransaction.create(user, account, category, "Aluguel", BigDecimal.ONE, date, TransactionType.EXPENSE).getType());
    }

    @Test
    void rejectsInvalidAmount() {
        for (var amount:new String[] {
            "0", "-0.01", "1.001", "10000000000000"
        }
        )assertThrows(IllegalArgumentException.class, ()->FinancialTransaction.create(user, account, category, "Compra", new BigDecimal(amount), LocalDate.now(), TransactionType.EXPENSE));
    }

    @Test
    void rejectsMissingReferencesAndBlankDescription() {
        assertThrows(IllegalArgumentException.class, ()->FinancialTransaction.create(user, null, category, "Compra", BigDecimal.ONE, LocalDate.now(), TransactionType.EXPENSE));
        assertThrows(IllegalArgumentException.class, ()->FinancialTransaction.create(user, account, category, " ", BigDecimal.ONE, LocalDate.now(), TransactionType.EXPENSE));
    }
}
