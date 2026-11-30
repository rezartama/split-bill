package com.example.splitbill.controller;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.splitbill.model.Expense;
import com.example.splitbill.model.Group;
import com.example.splitbill.model.Settlement;
import com.example.splitbill.request.ExpenseRequest;
import com.example.splitbill.request.GroupRequest;
import com.example.splitbill.service.BillService;

import java.util.UUID;

@RestController
@RequestMapping("/api/groups")
final class BillController {
	
	@Autowired
    private BillService service;

    @PostMapping
    public ResponseEntity<Group> create(@Valid @RequestBody GroupRequest request, UriComponentsBuilder uriBuilder) {
        Group group = service.createGroup(request);
        return ResponseEntity.created(uriBuilder.path("/api/groups/{id}").buildAndExpand(group.getId()).toUri())
                .body(group);
    }

    @GetMapping("/{id}")
    public Group get(@PathVariable UUID id) {
        return service.getGroup(id);
    }

    @PostMapping("/{id}/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public Expense addExpense(@PathVariable UUID id, @Valid @RequestBody ExpenseRequest request) {
        return service.addExpense(id, request);
    }

    @GetMapping("/{id}/settlement")
    public Settlement settlement(@PathVariable UUID id) {
        return service.settlement(id);
    }
}
