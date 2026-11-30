package com.example.splitbill.request;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.example.splitbill.model.ShareInput;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ExpenseRequest {
    @NotBlank
    @Size(max = 120)
    private String description;

    @NotNull
    private UUID paidBy;

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 12, fraction = 2)
    private BigDecimal amount;

    @NotEmpty
    @Size(max = 100)
    private List<@NotNull @Valid ShareInput> shares;

    public ExpenseRequest() {
    }

    public ExpenseRequest(String description, UUID paidBy, BigDecimal amount,
                      List<ShareInput> shares) {
        this.description = description;
        this.paidBy = paidBy;
        this.amount = amount;
        this.shares = shares;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UUID getPaidBy() {
        return paidBy;
    }

    public void setPaidBy(UUID paidBy) {
        this.paidBy = paidBy;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public List<ShareInput> getShares() {
        return shares;
    }

    public void setShares(List<ShareInput> shares) {
        this.shares = shares;
    }
}