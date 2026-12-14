package com.fsd17.approval;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fsd17.approval.model.ApprovalRequest;
import com.fsd17.approval.model.User;
import com.fsd17.approval.model.enums.RequestCategory;
import com.fsd17.approval.model.enums.RequestPriority;
import com.fsd17.approval.model.enums.RequestStatus;
import com.fsd17.approval.model.enums.Role;
import com.fsd17.approval.repository.ApprovalRequestRepository;
import com.fsd17.approval.repository.UserRepository;
import com.fsd17.approval.security.JwtService;
import com.fsd17.approval.security.UserPrincipal;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration,org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration"
})
@AutoConfigureMockMvc
class SecurityAndControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private ApprovalRequestRepository requestRepository;

    @MockitoBean
    private MongoTemplate mongoTemplate;

    @Test
    void unauthenticatedRequestsAreRejectedWith401() throws Exception {
        mockMvc.perform(get("/api/requests"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void creatorCannotApproveOrViewPendingQueue() throws Exception {
        User creator = User.builder()
                .id("u-creator")
                .name("Creator")
                .email("creator@example.com")
                .role(Role.CREATOR)
                .createdAt(Instant.now())
                .build();
        when(userRepository.findById("u-creator")).thenReturn(Optional.of(creator));
        String token = jwtService.generateToken(new UserPrincipal(creator));

        mockMvc.perform(get("/api/requests/pending")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/requests/req-1/approve")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"trying\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void approverCanApproveAnotherUsersRequest() throws Exception {
        User approver = User.builder()
                .id("u-approver")
                .name("Approver")
                .email("approver@example.com")
                .role(Role.APPROVER)
                .createdAt(Instant.now())
                .build();
        ApprovalRequest req = ApprovalRequest.builder()
                .id("req-9")
                .requestNumber("REQ-999")
                .title("VPN Access")
                .description("Need staging VPN")
                .category(RequestCategory.ACCESS)
                .priority(RequestPriority.HIGH)
                .status(RequestStatus.PENDING)
                .createdByUserId("u-creator")
                .createdByName("Creator")
                .createdByEmail("creator@example.com")
                .createdAt(Instant.now())
                .build();

        when(userRepository.findById("u-approver")).thenReturn(Optional.of(approver));
        when(requestRepository.findById("req-9")).thenReturn(Optional.of(req));
        when(requestRepository.save(any(ApprovalRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        String token = jwtService.generateToken(new UserPrincipal(approver));

        mockMvc.perform(post("/api/requests/req-9/approve")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Verified\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.decision.approverId").value("u-approver"));
    }
}
