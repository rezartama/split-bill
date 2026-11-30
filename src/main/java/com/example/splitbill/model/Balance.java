package com.example.splitbill.model;

import java.math.BigDecimal;

public class Balance {
    private final Participant participant;
    private final BigDecimal netAmount;

    public Balance(Participant participant, BigDecimal netAmount) {
        this.participant = participant;
        this.netAmount = netAmount;
    }

    public Participant getParticipant() {
        return participant;
    }

    public BigDecimal getNetAmount() {
        return netAmount;
    }
}