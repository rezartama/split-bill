package com.example.splitbill.model;

import java.math.BigDecimal;

public class Transfer {
    private final Participant from;
    private final Participant to;
    private final BigDecimal amount;

    public Transfer(Participant from, Participant to, BigDecimal amount) {
        this.from = from;
        this.to = to;
        this.amount = amount;
    }

    public Participant getFrom() {
        return from;
    }

    public Participant getTo() {
        return to;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}