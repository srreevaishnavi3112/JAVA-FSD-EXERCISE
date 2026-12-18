package com.example.approval.dto.request;

import java.time.Instant;

import com.example.approval.model.enums.HistoryAction;
import com.example.approval.model.enums.RequestStatus;

public record HistoryEntryResponseDto(
        HistoryAction action,
        RequestStatus fromStatus,
        RequestStatus toStatus,
        RequestActorDto performedBy,
        String remarks,
        Instant at) {
}
