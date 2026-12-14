package com.fsd17.approval.dto.request;

import jakarta.validation.constraints.Size;

public record RequestDecisionDto(
        @Size(max = 500, message = "Comment must be at most 500 characters")
        String comment) {
}
