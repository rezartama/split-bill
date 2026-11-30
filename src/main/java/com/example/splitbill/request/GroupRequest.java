package com.example.splitbill.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class GroupRequest {
    @NotBlank
    @Size(max = 120)
    private String name;

    @NotEmpty
    @Size(max = 100)
    private List<@NotBlank @Size(max = 80) String> participants;

    public GroupRequest() {
    }

    public GroupRequest(String name, List<String> participants) {
        this.name = name;
        this.participants = participants;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getParticipants() {
        return participants;
    }

    public void setParticipants(List<String> participants) {
        this.participants = participants;
    }
}