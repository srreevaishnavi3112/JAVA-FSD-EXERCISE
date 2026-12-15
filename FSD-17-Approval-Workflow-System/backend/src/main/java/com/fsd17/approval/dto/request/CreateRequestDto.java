package com.fsd17.approval.dto.request;

import com.fsd17.approval.model.enums.RequestCategory;
import com.fsd17.approval.model.enums.RequestPriority;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateRequestDto(
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must be at most 150 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        @NotNull(message = "Category is required")
        RequestCategory category,

        @NotNull(message = "Priority is required")
        RequestPriority priority,

        @DecimalMin(value = "0.0", inclusive = true, message = "Amount must be zero or positive")
        BigDecimal amount) {
}
