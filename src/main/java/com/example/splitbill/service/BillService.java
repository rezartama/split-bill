package com.example.splitbill.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.splitbill.model.*;
import com.example.splitbill.request.ExpenseRequest;
import com.example.splitbill.request.GroupRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class BillService {
	
    private static final BigDecimal CENT = new BigDecimal("0.01");

    private final ConcurrentHashMap<UUID, GroupState> groups = new ConcurrentHashMap<>();
    private final SettlementCalculator calculator;

    public BillService(SettlementCalculator calculator) {
        this.calculator = calculator;
    }
    
    public Group createGroup(GroupRequest request) {
        List<Participant> participants = request.getParticipants().stream()
                .map(name -> new Participant(UUID.randomUUID(), name.strip())).toList();
        Group group = new Group(UUID.randomUUID(), request.getName().strip(), participants);
        groups.put(group.getId(), new GroupState(group));
        return group;
    }

    public Group getGroup(UUID groupId) {
        return requireGroup(groupId).group;
    }

    public Expense addExpense(UUID groupId, ExpenseRequest request) {
        GroupState state = requireGroup(groupId);
        var members = state.group.getParticipants().stream().map(Participant::getId).collect(Collectors.toSet());
        if (!members.contains(request.getPaidBy())) {
            throw badRequest("paidBy must be a participant in this group");
        }
        var beneficiaries = new HashSet<UUID>();
        for (ShareInput input : request.getShares()) {
            if (!members.contains(input.getParticipantId()) || !beneficiaries.add(input.getParticipantId())) {
                throw badRequest("Each beneficiary must be a distinct participant in this group");
            }
        }
        BigDecimal amount = request.getAmount().setScale(2);
        List<Share> shares = calculateShares(amount, request.getShares());
        Expense expense = new Expense(UUID.randomUUID(), request.getDescription().strip(), request.getPaidBy(), amount, shares);
        state.add(expense);
        return expense;
    }

    public Settlement settlement(UUID groupId) {
        GroupState state = requireGroup(groupId);
        return calculator.calculate(state.group, state.snapshot());
    }

    private List<Share> calculateShares(BigDecimal total, List<ShareInput> inputs) {
        long explicitAmounts = inputs.stream().filter(input -> input.getAmount() != null).count();
        if (explicitAmounts == inputs.size()) {
            List<Share> shares = inputs.stream()
                    .map(input -> new Share(input.getParticipantId(), input.getAmount().setScale(2))).toList();
            BigDecimal sum = shares.stream().map(Share::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (sum.compareTo(total) != 0) {
                throw badRequest("Exact shares must add up to the expense amount");
            }
            return shares;
        }
        if (explicitAmounts != 0) {
            throw badRequest("Provide an amount for every share or omit all share amounts");
        }
        BigDecimal count = BigDecimal.valueOf(inputs.size());
        BigDecimal base = total.divide(count, 2, RoundingMode.DOWN);
        int extraCents = total.subtract(base.multiply(count)).movePointRight(2).intValueExact();
        var shares = new ArrayList<Share>();
        for (int i = 0; i < inputs.size(); i++) {
            BigDecimal amount = i < extraCents ? base.add(CENT) : base;
            shares.add(new Share(inputs.get(i).getParticipantId(), amount));
        }
        return List.copyOf(shares);
    }

    private GroupState requireGroup(UUID groupId) {
        GroupState state = groups.get(groupId);
        if (state == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bill group not found");
        }
        return state;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static final class GroupState {
        private final Group group;
        private final List<Expense> expenses = new ArrayList<>();

        private GroupState(Group group) {
            this.group = group;
        }

        private synchronized void add(Expense expense) {
            expenses.add(expense);
        }

        private synchronized List<Expense> snapshot() {
            return List.copyOf(expenses);
        }
    }
}
