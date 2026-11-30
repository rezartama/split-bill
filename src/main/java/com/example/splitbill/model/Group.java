package com.example.splitbill.model;

import java.util.List;
import java.util.UUID;

public class Group {
        private final UUID id;
        private final String name;
        private final List<Participant> participants;

        public Group(UUID id, String name, List<Participant> participants) {
            this.id = id;
            this.name = name;
            this.participants = participants;
        }

        public UUID getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public List<Participant> getParticipants() {
            return participants;
        }
    }