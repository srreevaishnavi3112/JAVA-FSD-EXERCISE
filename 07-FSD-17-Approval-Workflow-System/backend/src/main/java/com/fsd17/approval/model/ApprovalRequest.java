package com.fsd17.approval.model;

import com.fsd17.approval.model.enums.RequestCategory;
import com.fsd17.approval.model.enums.RequestPriority;
import com.fsd17.approval.model.enums.RequestStatus;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "approval_requests")
public class ApprovalRequest {
    @Id
    private String id;

    @Indexed(unique = true)
    private String requestNumber;

    private String title;
    private String description;
    private RequestCategory category;
    private RequestPriority priority;
    private BigDecimal amount;

    @Indexed
    private RequestStatus status;

    @Indexed
    private String createdByUserId;
    private String createdByName;
    private String createdByEmail;

    private Decision decision;

    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Decision {
        private RequestStatus outcome;
        private String approverId;
        private String approverName;
        private String approverEmail;
        private String comment;
        private Instant decidedAt;
    }
}
