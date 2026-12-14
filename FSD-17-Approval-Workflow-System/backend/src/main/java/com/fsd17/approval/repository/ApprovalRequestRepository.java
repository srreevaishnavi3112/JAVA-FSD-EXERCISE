package com.fsd17.approval.repository;

import com.fsd17.approval.model.ApprovalRequest;
import com.fsd17.approval.model.enums.RequestStatus;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ApprovalRequestRepository extends MongoRepository<ApprovalRequest, String> {
    List<ApprovalRequest> findAllByOrderByCreatedAtDesc();
    List<ApprovalRequest> findByStatusOrderByCreatedAtDesc(RequestStatus status);
    List<ApprovalRequest> findByCreatedByUserIdOrderByCreatedAtDesc(String createdByUserId);
    List<ApprovalRequest> findByCreatedByUserIdAndStatusOrderByCreatedAtDesc(String createdByUserId, RequestStatus status);
}
