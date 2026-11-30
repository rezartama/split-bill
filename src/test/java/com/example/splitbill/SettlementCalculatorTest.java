package com.example.splitbill;

import org.junit.jupiter.api.Test;

import com.example.splitbill.model.*;
import com.example.splitbill.request.ExpenseRequest;
import com.example.splitbill.request.GroupRequest;
import com.example.splitbill.service.BillService;
import com.example.splitbill.service.SettlementCalculator;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class SettlementCalculatorTest {
	
    private final BillService service = new BillService(new SettlementCalculator("rezartama"));

    @Test
    void netsExpensesAndDistributesTheRemainderCent() {
        Group group = service.createGroup(new GroupRequest("Trip", List.of("Ari", "Bima", "Citra")));
        var ari = group.getParticipants().get(0);
        var bima = group.getParticipants().get(1);
        var citra = group.getParticipants().get(2);

        service.addExpense(group.getId(), new ExpenseRequest("Lunch", ari.getId(), money("100.00"), List.of(
                new ShareInput(ari.getId(), null), new ShareInput(bima.getId(), null), new ShareInput(citra.getId(), null))));
        service.addExpense(group.getId(), new ExpenseRequest("Taxi", bima.getId(), money("20.10"), List.of(
                new ShareInput(ari.getId(), money("10.05")), new ShareInput(bima.getId(), money("10.05")))));

        Settlement result = service.settlement(group.getId());
        assertThat(result.getTotalExpenses()).isEqualTo(money("120.10"));
        assertThat(result.getBalances()).containsExactly(
                new Balance(ari, money("56.61")),
                new Balance(bima, money("-23.28")),
                new Balance(citra, money("-33.33")));
        assertThat(result.getTransfers()).containsExactly(
                new Transfer(citra, ari, money("33.33")), new Transfer(bima, ari, money("23.28")));
        assertThat(result.getServiceChargePct()).isEqualTo(7);
        assertThat(result.getServiceChargeAmount()).isEqualTo(money("8.41"));
    }

    @Test
    void reportsZeroForAnEmptyGroup() {
        Group group = service.createGroup(new GroupRequest("Lunch", List.of("Ari")));
        Settlement result = service.settlement(group.getId());
        assertThat(result.getTransfers()).isEmpty();
        assertThat(result.getServiceChargeAmount()).isEqualTo(money("0.00"));
        assertThat(result.getTotalExpenses()).isEqualTo(money("0.00"));
    }

    @Test
    void rejectsInvalidExactSharesWithoutChangingSettlement() {
        Group group = service.createGroup(new GroupRequest("Lunch", List.of("Ari")));
        UUID ari = group.getParticipants().get(0).getId();
        var expense = new ExpenseRequest("Food", ari, money("10.00"), List.of(new ShareInput(ari, money("9.99"))));
        assertThatThrownBy(() -> service.addExpense(group.getId(), expense))
                .hasMessageContaining("Exact shares must add up");
        assertThat(service.settlement(group.getId()).getTotalExpenses()).isEqualTo(money("0.00"));
    }

    private static BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }
}
