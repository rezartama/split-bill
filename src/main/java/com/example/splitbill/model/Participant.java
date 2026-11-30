package com.example.splitbill.model;

import java.util.UUID;

public class Participant {
    private final UUID id;
    private final String name;

    public Participant(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}