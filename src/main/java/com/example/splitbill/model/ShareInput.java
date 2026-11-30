package com.example.splitbill.model;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public class ShareInput {
        @NotNull
        private UUID participantId;

        @DecimalMin("0.01")
        @Digits(integer = 12, fraction = 2)
        private BigDecimal amount;

        public ShareInput() {
        }

        public ShareInput(UUID participantId, BigDecimal amount) {
            this.participantId = participantId;
            this.amount = amount;
        }

        public UUID getParticipantId() {
            return participantId;
        }

        public void setParticipantId(UUID participantId) {
            this.participantId = participantId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }
