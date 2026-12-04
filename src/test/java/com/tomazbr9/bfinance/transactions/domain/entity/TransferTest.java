package com.tomazbr9.bfinance.transactions.domain.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TransferTest {

    private final UUID userId = UUID.randomUUID();
    private final UUID sourceAccountId = UUID.randomUUID();
    private final UUID destinationAccountId = UUID.randomUUID();
    private final LocalDate transferDate = LocalDate.of(2026, 12, 4);

    @Test
    void createsTransferBetweenDistinctAccounts() {
        Transfer transfer = Transfer.create(
                userId,
                sourceAccountId,
                destinationAccountId,
                new BigDecimal("150"),
                transferDate,
                "  Reserva  "
        );

        assertNotNull(transfer.getId());
        assertEquals(userId, transfer.getUserId());
        assertEquals(sourceAccountId, transfer.getSourceAccountId());
        assertEquals(destinationAccountId, transfer.getDestinationAccountId());
        assertEquals(new BigDecimal("150.00"), transfer.getAmount());
        assertEquals("Reserva", transfer.getDescription());
    }

    @Test
    void rejectsTransferToSameAccount() {
        assertThrows(IllegalArgumentException.class, () -> Transfer.create(
                userId, sourceAccountId, sourceAccountId, BigDecimal.TEN, transferDate, null
        ));
    }

    @Test
    void rejectsNonPositiveAmount() {
        for (String value : new String[]{"0", "-10.00"}) {
            assertThrows(IllegalArgumentException.class, () -> Transfer.create(
                    userId, sourceAccountId, destinationAccountId,
                    new BigDecimal(value), transferDate, null
            ));
        }
    }

    @Test
    void rejectsFractionalCentAndExcessiveAmount() {
        for (String value : new String[]{"10.001", "10000000000000"}) {
            assertThrows(IllegalArgumentException.class, () -> Transfer.create(
                    userId, sourceAccountId, destinationAccountId,
                    new BigDecimal(value), transferDate, null
            ));
        }
    }

    @Test
    void acceptsFutureDateAndOptionalDescription() {
        LocalDate futureDate = transferDate.plusDays(5);

        Transfer transfer = Transfer.create(
                userId, sourceAccountId, destinationAccountId,
                BigDecimal.ONE, futureDate, null
        );

        assertEquals(futureDate, transfer.getDate());
        assertNull(transfer.getDescription());
    }

    @Test
    void rejectsMissingOwnerAndAccountReferences() {
        assertThrows(IllegalArgumentException.class, () -> Transfer.create(
                null, sourceAccountId, destinationAccountId, BigDecimal.ONE, transferDate, null
        ));

        assertThrows(IllegalArgumentException.class, () -> Transfer.create(
                userId, null, destinationAccountId, BigDecimal.ONE, transferDate, null
        ));

        assertThrows(IllegalArgumentException.class, () -> Transfer.create(
                userId, sourceAccountId, null, BigDecimal.ONE, transferDate, null
        ));
    }
}
