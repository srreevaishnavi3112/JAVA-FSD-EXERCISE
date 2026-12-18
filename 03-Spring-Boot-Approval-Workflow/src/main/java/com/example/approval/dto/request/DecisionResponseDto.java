package com.example.approval.dto.request;

import java.time.Instant;

import com.example.approval.model.enums.DecisionOutcome;

public record DecisionResponseDto(
        DecisionOutcome outcome,
        RequestActorDto by,
        String reason,
        Instant at) {
}
