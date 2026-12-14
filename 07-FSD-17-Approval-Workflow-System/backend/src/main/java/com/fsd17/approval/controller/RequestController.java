package com.fsd17.approval.controller;

import com.fsd17.approval.dto.common.ApiResponse;
import com.fsd17.approval.dto.request.CreateRequestDto;
import com.fsd17.approval.dto.request.RequestDecisionDto;
import com.fsd17.approval.dto.request.RequestResponseDto;
import com.fsd17.approval.model.enums.RequestStatus;
import com.fsd17.approval.security.UserPrincipal;
import com.fsd17.approval.service.RequestService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<ApiResponse<RequestResponseDto>> create(
            @Valid @RequestBody CreateRequestDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        RequestResponseDto created = requestService.create(dto, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Approval request submitted", created));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<ApiResponse<List<RequestResponseDto>>> myRequests(
            @RequestParam(required = false) RequestStatus status,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Creator requests fetched",
                requestService.getMyRequests(principal, status)));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('APPROVER')")
    public ResponseEntity<ApiResponse<List<RequestResponseDto>>> pendingRequests(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Pending approval requests fetched",
                requestService.getPendingRequests(principal)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RequestResponseDto>>> list(
            @RequestParam(required = false) RequestStatus status,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Approval requests fetched",
                requestService.listRequests(principal, status)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RequestResponseDto>> getById(
            @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Approval request fetched",
                requestService.getById(id, principal)));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('APPROVER')")
    public ResponseEntity<ApiResponse<RequestResponseDto>> approve(
            @PathVariable String id,
            @Valid @RequestBody(required = false) RequestDecisionDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Request approved",
                requestService.decide(id, dto, principal, true)));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('APPROVER')")
    public ResponseEntity<ApiResponse<RequestResponseDto>> reject(
            @PathVariable String id,
            @Valid @RequestBody(required = false) RequestDecisionDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Request rejected",
                requestService.decide(id, dto, principal, false)));
    }
}
