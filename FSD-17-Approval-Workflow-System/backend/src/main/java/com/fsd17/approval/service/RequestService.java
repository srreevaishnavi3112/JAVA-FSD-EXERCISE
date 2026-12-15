package com.fsd17.approval.service;

import com.fsd17.approval.dto.request.CreateRequestDto;
import com.fsd17.approval.dto.request.RequestDecisionDto;
import com.fsd17.approval.dto.request.RequestResponseDto;
import com.fsd17.approval.exception.BadRequestException;
import com.fsd17.approval.exception.ForbiddenException;
import com.fsd17.approval.exception.ResourceNotFoundException;
import com.fsd17.approval.mapper.DtoMapper;
import com.fsd17.approval.model.ApprovalRequest;
import com.fsd17.approval.model.User;
import com.fsd17.approval.model.enums.RequestStatus;
import com.fsd17.approval.model.enums.Role;
import com.fsd17.approval.repository.ApprovalRequestRepository;
import com.fsd17.approval.repository.UserRepository;
import com.fsd17.approval.security.UserPrincipal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class RequestService {

    private final ApprovalRequestRepository requests;
    private final UserRepository users;

    public RequestService(ApprovalRequestRepository requests, UserRepository users) {
        this.requests = requests;
        this.users = users;
    }

    public RequestResponseDto create(CreateRequestDto dto, UserPrincipal principal) {
        User user = loadUser(principal.getId());
        if (user.getRole() != Role.CREATOR) {
            throw new ForbiddenException("Only CREATOR users can submit approval requests");
        }

        Instant now = Instant.now();
        ApprovalRequest entity = ApprovalRequest.builder()
                .requestNumber(generateRequestNumber())
                .title(dto.title().trim())
                .description(dto.description().trim())
                .category(dto.category())
                .priority(dto.priority())
                .amount(dto.amount())
                .status(RequestStatus.PENDING)
                .createdByUserId(user.getId())
                .createdByName(user.getName())
                .createdByEmail(user.getEmail())
                .createdAt(now)
                .updatedAt(now)
                .build();

        return DtoMapper.request(requests.save(entity));
    }

    public List<RequestResponseDto> getMyRequests(UserPrincipal principal, RequestStatus status) {
        User user = loadUser(principal.getId());
        if (user.getRole() != Role.CREATOR) {
            throw new ForbiddenException("Only CREATOR users can access creator request history");
        }
        List<ApprovalRequest> list = (status == null)
                ? requests.findByCreatedByUserIdOrderByCreatedAtDesc(user.getId())
                : requests.findByCreatedByUserIdAndStatusOrderByCreatedAtDesc(user.getId(), status);
        return list.stream().map(DtoMapper::request).toList();
    }

    public List<RequestResponseDto> getPendingRequests(UserPrincipal principal) {
        User user = loadUser(principal.getId());
        if (user.getRole() != Role.APPROVER) {
            throw new ForbiddenException("Only APPROVER users can view all pending approval requests");
        }
        return requests.findByStatusOrderByCreatedAtDesc(RequestStatus.PENDING)
                .stream()
                .map(DtoMapper::request)
                .toList();
    }

    public List<RequestResponseDto> listRequests(UserPrincipal principal, RequestStatus status) {
        User user = loadUser(principal.getId());
        if (user.getRole() == Role.CREATOR) {
            return getMyRequests(principal, status);
        }
        List<ApprovalRequest> list = (status == null)
                ? requests.findAllByOrderByCreatedAtDesc()
                : requests.findByStatusOrderByCreatedAtDesc(status);
        return list.stream().map(DtoMapper::request).toList();
    }

    public RequestResponseDto getById(String id, UserPrincipal principal) {
        User user = loadUser(principal.getId());
        ApprovalRequest request = findRequest(id);
        if (user.getRole() == Role.CREATOR && !isCreator(request, user)) {
            throw new ForbiddenException("You can only view your own approval requests");
        }
        return DtoMapper.request(request);
    }

    public RequestResponseDto decide(String id, RequestDecisionDto dto, UserPrincipal principal, boolean approve) {
        User approver = loadUser(principal.getId());
        if (approver.getRole() != Role.APPROVER) {
            throw new ForbiddenException("Only APPROVER users can approve or reject requests");
        }

        ApprovalRequest request = findRequest(id);

        // Critical Business Rule: A creator must not be allowed to approve (or decide on) their own request.
        if (isCreator(request, approver)) {
            throw new ForbiddenException("A creator is not allowed to approve or reject their own request");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BadRequestException("Only PENDING requests can be approved or rejected");
        }

        Instant now = Instant.now();
        RequestStatus outcome = approve ? RequestStatus.APPROVED : RequestStatus.REJECTED;
        String comment = (dto != null && dto.comment() != null && !dto.comment().isBlank())
                ? dto.comment().trim()
                : null;

        request.setStatus(outcome);
        request.setUpdatedAt(now);
        request.setDecision(ApprovalRequest.Decision.builder()
                .outcome(outcome)
                .approverId(approver.getId())
                .approverName(approver.getName())
                .approverEmail(approver.getEmail())
                .comment(comment)
                .decidedAt(now)
                .build());

        return DtoMapper.request(requests.save(request));
    }

    private User loadUser(String userId) {
        return users.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    private ApprovalRequest findRequest(String id) {
        return requests.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Approval request not found"));
    }

    private boolean isCreator(ApprovalRequest request, User user) {
        boolean sameId = request.getCreatedByUserId() != null
                && request.getCreatedByUserId().equals(user.getId());
        boolean sameEmail = request.getCreatedByEmail() != null
                && user.getEmail() != null
                && request.getCreatedByEmail().equalsIgnoreCase(user.getEmail());
        return sameId || sameEmail;
    }

    private String generateRequestNumber() {
        return "REQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
