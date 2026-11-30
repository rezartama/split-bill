package com.example.splitbill.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class Expense {
        private final UUID id;
        private final String description;
        private final UUID paidBy;
        private final BigDecimal amount;
        private final List<Share> shares;

        public Expense(UUID id, String description, UUID paidBy, BigDecimal amount,
                       List<Share> shares) {
            this.id = id;
            this.description = description;
            this.paidBy = paidBy;
            this.amount = amount;
            this.shares = shares;
        }

        public UUID getId() {
            return id;
        }

        public String getDescription() {
            return description;
        }

        public UUID getPaidBy() {
            return paidBy;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public List<Share> getShares() {
            return shares;
        }
    }