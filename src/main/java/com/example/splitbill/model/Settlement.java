package com.example.splitbill.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Settlement {
    private final UUID groupId;
    private final BigDecimal totalExpenses;
    private final List<Balance> balances;
    private final List<Transfer> transfers;
    private final int serviceChargePct;
    private final BigDecimal serviceChargeAmount;

    public Settlement(UUID groupId, BigDecimal totalExpenses,
                      List<Balance> balances, List<Transfer> transfers,
                      int serviceChargePct, BigDecimal serviceChargeAmount) {
        this.groupId = groupId;
        this.totalExpenses = totalExpenses;
        this.balances = balances;
        this.transfers = transfers;
        this.serviceChargePct = serviceChargePct;
        this.serviceChargeAmount = serviceChargeAmount;
    }

    public UUID getGroupId() {
        return groupId;
    }

    public BigDecimal getTotalExpenses() {
        return totalExpenses;
    }

    public List<Balance> getBalances() {
        return balances;
    }

    public List<Transfer> getTransfers() {
        return transfers;
    }

    @JsonProperty("service_charge_pct")
    public int getServiceChargePct() {
        return serviceChargePct;
    }

    @JsonProperty("service_charge_amount")
    public BigDecimal getServiceChargeAmount() {
        return serviceChargeAmount;
    }
}