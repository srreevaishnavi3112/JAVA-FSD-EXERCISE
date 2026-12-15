package com.fsd17.approval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.fsd17.approval.dto.request.CreateRequestDto;
import com.fsd17.approval.dto.request.RequestDecisionDto;
import com.fsd17.approval.dto.request.RequestResponseDto;
import com.fsd17.approval.exception.BadRequestException;
import com.fsd17.approval.exception.ForbiddenException;
import com.fsd17.approval.model.ApprovalRequest;
import com.fsd17.approval.model.User;
import com.fsd17.approval.model.enums.RequestCategory;
import com.fsd17.approval.model.enums.RequestPriority;
import com.fsd17.approval.model.enums.RequestStatus;
import com.fsd17.approval.model.enums.Role;
import com.fsd17.approval.repository.ApprovalRequestRepository;
import com.fsd17.approval.repository.UserRepository;
import com.fsd17.approval.security.UserPrincipal;
import com.fsd17.approval.service.RequestService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RequestServiceTest {

    @Mock
    private ApprovalRequestRepository requestRepository;

    @Mock
    private UserRepository userRepository;

    private RequestService requestService;
    private User creator;
    private User approver;

    @BeforeEach
    void setUp() {
        requestService = new RequestService(requestRepository, userRepository);
        creator = User.builder()
                .id("creator-1")
                .name("Alice Creator")
                .email("alice@example.com")
                .role(Role.CREATOR)
                .createdAt(Instant.now())
                .build();

        approver = User.builder()
                .id("approver-1")
                .name("Bob Approver")
                .email("bob@example.com")
                .role(Role.APPROVER)
                .createdAt(Instant.now())
                .build();
    }

    @Test
    void creatorCanCreatePendingRequest() {
        when(userRepository.findById("creator-1")).thenReturn(Optional.of(creator));
        when(requestRepository.save(any(ApprovalRequest.class))).thenAnswer(inv -> {
            ApprovalRequest saved = inv.getArgument(0);
            saved.setId("req-101");
            return saved;
        });

        CreateRequestDto dto = new CreateRequestDto(
                "Cloud Server Budget",
                "Monthly staging environment compute budget",
                RequestCategory.EXPENSE,
                RequestPriority.HIGH,
                new BigDecimal("450.00"));

        RequestResponseDto result = requestService.create(dto, new UserPrincipal(creator));
        assertEquals(RequestStatus.PENDING, result.status());
        assertEquals("creator-1", result.createdBy().userId());
        assertNotNull(result.requestNumber());
    }

    @Test
    void approverCannotCreateRequest() {
        when(userRepository.findById("approver-1")).thenReturn(Optional.of(approver));
        CreateRequestDto dto = new CreateRequestDto(
                "Laptop Purchase",
                "Need new workstation",
                RequestCategory.PROCUREMENT,
                RequestPriority.MEDIUM,
                new BigDecimal("1200.00"));

        assertThrows(ForbiddenException.class, () -> requestService.create(dto, new UserPrincipal(approver)));
    }

    @Test
    void creatorCannotApproveOwnRequestEvenIfRoleWereApprover() {
        User selfApprovingUser = User.builder()
                .id("creator-1")
                .name("Alice Creator")
                .email("alice@example.com")
                .role(Role.APPROVER)
                .build();

        ApprovalRequest existing = ApprovalRequest.builder()
                .id("req-1")
                .requestNumber("REQ-001")
                .title("Travel Reimbursement")
                .status(RequestStatus.PENDING)
                .createdByUserId("creator-1")
                .createdByName("Alice Creator")
                .createdByEmail("alice@example.com")
                .build();

        when(userRepository.findById("creator-1")).thenReturn(Optional.of(selfApprovingUser));
        when(requestRepository.findById("req-1")).thenReturn(Optional.of(existing));

        assertThrows(ForbiddenException.class, () ->
                requestService.decide("req-1", new RequestDecisionDto("Self-approved"),
                        new UserPrincipal(selfApprovingUser), true));
    }

    @Test
    void approverCanApproveAnotherCreatorsPendingRequest() {
        ApprovalRequest existing = ApprovalRequest.builder()
                .id("req-2")
                .requestNumber("REQ-002")
                .title("API Access")
                .status(RequestStatus.PENDING)
                .createdByUserId("creator-1")
                .createdByName("Alice Creator")
                .createdByEmail("alice@example.com")
                .build();

        when(userRepository.findById("approver-1")).thenReturn(Optional.of(approver));
        when(requestRepository.findById("req-2")).thenReturn(Optional.of(existing));
        when(requestRepository.save(any(ApprovalRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        RequestResponseDto result = requestService.decide(
                "req-2", new RequestDecisionDto("Approved for Q4"), new UserPrincipal(approver), true);

        assertEquals(RequestStatus.APPROVED, result.status());
        assertEquals("approver-1", result.decision().approverId());
        assertEquals("Approved for Q4", result.decision().comment());
    }

    @Test
    void cannotDecideAlreadyApprovedRequest() {
        ApprovalRequest existing = ApprovalRequest.builder()
                .id("req-3")
                .requestNumber("REQ-003")
                .title("Software License")
                .status(RequestStatus.APPROVED)
                .createdByUserId("creator-1")
                .createdByEmail("alice@example.com")
                .build();

        when(userRepository.findById("approver-1")).thenReturn(Optional.of(approver));
        when(requestRepository.findById("req-3")).thenReturn(Optional.of(existing));

        assertThrows(BadRequestException.class, () ->
                requestService.decide("req-3", new RequestDecisionDto("Rejecting"),
                        new UserPrincipal(approver), false));
    }
}
