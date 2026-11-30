package com.example.splitbill.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.example.splitbill.model.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Component
public final class SettlementCalculator {
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
    private final int serviceChargePct;

    public SettlementCalculator(@Value("${split-bill.github-username}") String username) {
        String normalized = username.strip().toLowerCase(Locale.ROOT);
        if (!normalized.matches("[a-z0-9]+(?:-[a-z0-9]+)*") || normalized.length() > 39) {
            throw new IllegalArgumentException("GITHUB_USERNAME must be a valid GitHub username");
        }
        serviceChargePct = normalized.codePoints().sum() % 10;
    }

    public Settlement calculate(Group group, List<Expense> expenses) {
        var amounts = new HashMap<UUID, BigDecimal>();
        group.getParticipants().forEach(participant -> amounts.put(participant.getId(), ZERO));
        BigDecimal total = ZERO;
        for (Expense expense : expenses) {
            total = total.add(expense.getAmount());
            amounts.merge(expense.getPaidBy(), expense.getAmount(), BigDecimal::add);
            for (Share share : expense.getShares()) {
                amounts.merge(share.getParticipantId(), share.getAmount().negate(), BigDecimal::add);
            }
        }
        List<Balance> balances = group.getParticipants().stream()
                .map(participant -> new Balance(participant, amounts.get(participant.getId())))
                .toList();
        BigDecimal charge = total.multiply(BigDecimal.valueOf(serviceChargePct))
                .movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
        return new Settlement(group.getId(), total, balances, transfers(balances), serviceChargePct, charge);
    }

    private List<Transfer> transfers(List<Balance> balances) {
        List<Balance> debtors = balances.stream().filter(balance -> balance.getNetAmount().signum() < 0)
                .sorted(Comparator.comparing(Balance::getNetAmount)).toList();
        List<Balance> creditors = balances.stream().filter(balance -> balance.getNetAmount().signum() > 0)
                .sorted(Comparator.comparing(Balance::getNetAmount).reversed()).toList();
        var transfers = new ArrayList<Transfer>();
        int debtorIndex = 0;
        int creditorIndex = 0;
        BigDecimal debt = ZERO;
        BigDecimal credit = ZERO;
        while (debtorIndex < debtors.size() && creditorIndex < creditors.size()) {
            Balance debtor = debtors.get(debtorIndex);
            Balance creditor = creditors.get(creditorIndex);
            if (debt.signum() == 0) {
                debt = debtor.getNetAmount().negate();
            }
            if (credit.signum() == 0) {
                credit = creditor.getNetAmount();
            }
            BigDecimal amount = debt.min(credit);
            transfers.add(new Transfer(debtor.getParticipant(), creditor.getParticipant(), amount));
            debt = debt.subtract(amount);
            credit = credit.subtract(amount);
            if (debt.signum() == 0) {
                debtorIndex++;
            }
            if (credit.signum() == 0) {
                creditorIndex++;
            }
        }
        return List.copyOf(transfers);
    }
}
