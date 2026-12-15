package com.fsd17.approval.mapper;

import com.fsd17.approval.dto.auth.UserResponseDto;
import com.fsd17.approval.dto.request.RequestResponseDto;
import com.fsd17.approval.model.ApprovalRequest;
import com.fsd17.approval.model.User;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static UserResponseDto user(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt());
    }

    public static RequestResponseDto request(ApprovalRequest r) {
        RequestResponseDto.CreatorInfo creator = new RequestResponseDto.CreatorInfo(
                r.getCreatedByUserId(),
                r.getCreatedByName(),
                r.getCreatedByEmail());

        RequestResponseDto.DecisionInfo decision = null;
        if (r.getDecision() != null) {
            ApprovalRequest.Decision d = r.getDecision();
            decision = new RequestResponseDto.DecisionInfo(
                    d.getOutcome(),
                    d.getApproverId(),
                    d.getApproverName(),
                    d.getApproverEmail(),
                    d.getComment(),
                    d.getDecidedAt());
        }

        return new RequestResponseDto(
                r.getId(),
                r.getRequestNumber(),
                r.getTitle(),
                r.getDescription(),
                r.getCategory(),
                r.getPriority(),
                r.getAmount(),
                r.getStatus(),
                creator,
                decision,
                r.getCreatedAt(),
                r.getUpdatedAt());
    }
}
