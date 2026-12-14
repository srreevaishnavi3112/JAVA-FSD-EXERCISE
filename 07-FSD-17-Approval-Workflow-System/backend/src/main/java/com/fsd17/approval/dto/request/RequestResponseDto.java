package com.fsd17.approval.dto.request;

import com.fsd17.approval.model.enums.RequestCategory;
import com.fsd17.approval.model.enums.RequestPriority;
import com.fsd17.approval.model.enums.RequestStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record RequestResponseDto(
        String id,
        String requestNumber,
        String title,
        String description,
        RequestCategory category,
        RequestPriority priority,
        BigDecimal amount,
        RequestStatus status,
        CreatorInfo createdBy,
        DecisionInfo decision,
        Instant createdAt,
        Instant updatedAt) {

    public record CreatorInfo(String userId, String name, String email) {
    }

    public record DecisionInfo(
            RequestStatus outcome,
            String approverId,
            String approverName,
            String approverEmail,
            String comment,
            Instant decidedAt) {
    }
}
