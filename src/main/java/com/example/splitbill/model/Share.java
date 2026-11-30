package com.example.splitbill.model;

import java.math.BigDecimal;
import java.util.UUID;

public class Share {
    private final UUID participantId;
    private final BigDecimal amount;

    public Share(UUID participantId, BigDecimal amount) {
        this.participantId = participantId;
        this.amount = amount;
    }

    public UUID getParticipantId() {
        return participantId;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}