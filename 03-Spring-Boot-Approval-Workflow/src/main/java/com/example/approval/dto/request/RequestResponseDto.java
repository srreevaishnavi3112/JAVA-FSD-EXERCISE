package com.example.approval.dto.request;

import java.time.Instant;
import java.util.List;

import com.example.approval.model.enums.RequestCategory;
import com.example.approval.model.enums.RequestPriority;
import com.example.approval.model.enums.RequestStatus;

/** Full request view returned by every /api/requests endpoint. */
public record RequestResponseDto(
        String id,
        String requestNo,
        String title,
        String description,
        RequestCategory category,
        RequestPriority priority,
        RequestStatus status,
        RequestActorDto createdBy,
        RequestActorDto assignedReviewer,
        Instant submittedAt,
        SlaResponseDto sla,
        Instant escalatedAt,
        DecisionResponseDto decision,
        Instant closedAt,
        Boolean archived,
        Instant archivedAt,
        Boolean deleted,
        Instant deletedAt,
        List<HistoryEntryResponseDto> history,
        Instant createdAt,
        Instant updatedAt,
        Long version) {
}
