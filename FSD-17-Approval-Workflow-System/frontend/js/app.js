(function () {
    const authSection = document.getElementById("auth-section");
    const creatorDashboard = document.getElementById("creator-dashboard");
    const approverDashboard = document.getElementById("approver-dashboard");
    const userControls = document.getElementById("user-controls");
    const userNameLabel = document.getElementById("user-name-label");
    const userRoleBadge = document.getElementById("user-role-badge");
    const toastEl = document.getElementById("toast");

    const loginForm = document.getElementById("login-form");
    const registerForm = document.getElementById("register-form");
    const tabLogin = document.getElementById("tab-login");
    const tabRegister = document.getElementById("tab-register");
    const apiUrlInput = document.getElementById("api-url-input");
    const saveApiUrlBtn = document.getElementById("save-api-url-btn");
    const apiStatusEl = document.getElementById("api-status");
    const loginSubmitBtn = document.getElementById("login-submit-btn");
    const registerSubmitBtn = document.getElementById("register-submit-btn");

    const creatorStatusFilter = document.getElementById("creator-status-filter");
    const approverStatusFilter = document.getElementById("approver-status-filter");

    const decisionModal = document.getElementById("decision-modal");
    const modalTitle = document.getElementById("modal-title");
    const modalSummary = document.getElementById("modal-request-summary");
    const modalComment = document.getElementById("modal-comment");
    const modalCancelBtn = document.getElementById("modal-cancel-btn");
    const modalConfirmBtn = document.getElementById("modal-confirm-btn");

    let currentUser = null;
    let pendingDecision = null;
    let toastTimer = null;

    function showToast(message, type = "success") {
        clearTimeout(toastTimer);
        toastEl.textContent = message;
        toastEl.className = `toast ${type}`;
        toastTimer = setTimeout(() => {
            toastEl.classList.add("hidden");
        }, 4500);
    }

    function escapeHtml(text) {
        const div = document.createElement("div");
        div.textContent = text == null ? "" : String(text);
        return div.innerHTML;
    }

    function formatDate(iso) {
        if (!iso) return "-";
        return new Date(iso).toLocaleString();
    }

    function switchAuthTab(tab) {
        const isLogin = tab === "login";
        tabLogin.classList.toggle("active", isLogin);
        tabRegister.classList.toggle("active", !isLogin);
        loginForm.classList.toggle("hidden", !isLogin);
        registerForm.classList.toggle("hidden", isLogin);
    }

    function renderRoleView() {
        authSection.classList.add("hidden");
        creatorDashboard.classList.add("hidden");
        approverDashboard.classList.add("hidden");
        userControls.classList.add("hidden");

        if (!currentUser) {
            authSection.classList.remove("hidden");
            return;
        }

        userControls.classList.remove("hidden");
        userNameLabel.textContent = `${currentUser.name} (${currentUser.email})`;
        userRoleBadge.textContent = currentUser.role;

        if (currentUser.role === "CREATOR") {
            creatorDashboard.classList.remove("hidden");
            loadCreatorRequests();
        } else if (currentUser.role === "APPROVER") {
            approverDashboard.classList.remove("hidden");
            loadApproverRequests();
        }
    }

    async function loadCreatorRequests() {
        try {
            const status = creatorStatusFilter.value;
            const [allRes, filteredRes] = await Promise.all([
                window.ApiClient.getMyRequests(""),
                status ? window.ApiClient.getMyRequests(status) : Promise.resolve(null)
            ]);
            const allItems = allRes.data || [];
            const displayItems = filteredRes ? (filteredRes.data || []) : allItems;

            document.getElementById("creator-stat-total").textContent = allItems.length;
            document.getElementById("creator-stat-pending").textContent = allItems.filter(r => r.status === "PENDING").length;
            document.getElementById("creator-stat-approved").textContent = allItems.filter(r => r.status === "APPROVED").length;
            document.getElementById("creator-stat-rejected").textContent = allItems.filter(r => r.status === "REJECTED").length;

            renderRequestList("creator-requests-list", displayItems, false);
        } catch (err) {
            showToast(err.message, "error");
            if (err.status === 401) {
                currentUser = null;
                renderRoleView();
            }
        }
    }

    async function loadApproverRequests() {
        try {
            const status = approverStatusFilter.value;
            const [allRes, filteredRes] = await Promise.all([
                window.ApiClient.getApproverRequests(""),
                status ? window.ApiClient.getApproverRequests(status) : Promise.resolve(null)
            ]);
            const allItems = allRes.data || [];
            const displayItems = filteredRes ? (filteredRes.data || []) : allItems;

            document.getElementById("approver-stat-total").textContent = allItems.length;
            document.getElementById("approver-stat-pending").textContent = allItems.filter(r => r.status === "PENDING").length;
            document.getElementById("approver-stat-approved").textContent = allItems.filter(r => r.status === "APPROVED").length;
            document.getElementById("approver-stat-rejected").textContent = allItems.filter(r => r.status === "REJECTED").length;

            renderRequestList("approver-requests-list", displayItems, true);
        } catch (err) {
            showToast(err.message, "error");
            if (err.status === 401) {
                currentUser = null;
                renderRoleView();
            }
        }
    }

    function renderRequestList(containerId, items, isApproverView) {
        const container = document.getElementById(containerId);
        if (!items.length) {
            container.innerHTML = `<div class="empty-state">No approval requests found for this view.</div>`;
            return;
        }

        container.innerHTML = items.map(req => {
            const amountBadge = req.amount != null
                ? `<span class="pill pill-tag">$${Number(req.amount).toFixed(2)}</span>`
                : "";
            const decisionHtml = req.decision
                ? `<div class="decision-box">
                        <strong>${escapeHtml(req.decision.outcome)}</strong> by ${escapeHtml(req.decision.approverName)}
                        (${escapeHtml(req.decision.approverEmail)}) on ${escapeHtml(formatDate(req.decision.decidedAt))}
                        ${req.decision.comment ? `<br/>Comment: ${escapeHtml(req.decision.comment)}` : ""}
                   </div>`
                : "";

            const isOwnRequest = currentUser && req.createdBy && req.createdBy.userId === currentUser.id;
            let actionsHtml = "";
            if (isApproverView && req.status === "PENDING") {
                if (isOwnRequest) {
                    actionsHtml = `<p class="muted">Self-approval disabled: creator cannot approve own request.</p>`;
                } else {
                    actionsHtml = `
                        <div class="request-actions">
                            <button class="btn btn-approve btn-sm" type="button" data-action="approve" data-id="${escapeHtml(req.id)}" data-title="${escapeHtml(req.title)}">Approve</button>
                            <button class="btn btn-reject btn-sm" type="button" data-action="reject" data-id="${escapeHtml(req.id)}" data-title="${escapeHtml(req.title)}">Reject</button>
                        </div>
                    `;
                }
            }

            return `
                <article class="request-item">
                    <div class="request-top">
                        <div>
                            <div class="request-title">${escapeHtml(req.requestNumber)} — ${escapeHtml(req.title)}</div>
                            <div class="request-meta">
                                <span>Creator: ${escapeHtml(req.createdBy?.name)} (${escapeHtml(req.createdBy?.email)})</span>
                                <span>Created: ${escapeHtml(formatDate(req.createdAt))}</span>
                            </div>
                        </div>
                        <div class="toolbar">
                            <span class="pill pill-tag">${escapeHtml(req.category)}</span>
                            <span class="pill pill-tag">${escapeHtml(req.priority)}</span>
                            ${amountBadge}
                            <span class="pill pill-${escapeHtml(req.status)}">${escapeHtml(req.status)}</span>
                        </div>
                    </div>
                    <p>${escapeHtml(req.description)}</p>
                    ${decisionHtml}
                    ${actionsHtml}
                </article>
            `;
        }).join("");

        if (isApproverView) {
            container.querySelectorAll("button[data-action]").forEach(btn => {
                btn.addEventListener("click", () => {
                    const approve = btn.dataset.action === "approve";
                    openDecisionModal(btn.dataset.id, btn.dataset.title, approve);
                });
            });
        }
    }

    function openDecisionModal(id, title, approve) {
        pendingDecision = { id, approve };
        modalTitle.textContent = approve ? "Approve Request" : "Reject Request";
        modalSummary.textContent = `${approve ? "Approve" : "Reject"} "${title}"?`;
        modalComment.value = "";
        modalConfirmBtn.textContent = approve ? "Confirm Approval" : "Confirm Rejection";
        modalConfirmBtn.className = `btn ${approve ? "btn-approve" : "btn-reject"}`;
        decisionModal.classList.remove("hidden");
    }

    function closeDecisionModal() {
        pendingDecision = null;
        decisionModal.classList.add("hidden");
    }

    tabLogin.addEventListener("click", () => switchAuthTab("login"));
    tabRegister.addEventListener("click", () => switchAuthTab("register"));

    async function checkBackendHealth() {
        apiStatusEl.textContent = "Checking / waking backend server (free tier may take ~60s)...";
        apiStatusEl.className = "api-status checking";
        try {
            await window.ApiClient.health();
            apiStatusEl.textContent = `Backend Online (${window.AppConfig.getApiBaseUrl()})`;
            apiStatusEl.className = "api-status ready";
        } catch (err) {
            apiStatusEl.textContent = `Backend waking or unreachable: ${err.message}`;
            apiStatusEl.className = "api-status error";
        }
    }

    apiUrlInput.value = window.AppConfig.getApiBaseUrl();
    saveApiUrlBtn.addEventListener("click", () => {
        const updated = window.AppConfig.setApiBaseUrl(apiUrlInput.value);
        apiUrlInput.value = updated;
        showToast(`Backend API URL updated to ${updated}`);
        checkBackendHealth();
    });

    loginForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        loginSubmitBtn.disabled = true;
        loginSubmitBtn.textContent = "Signing in... (waking server if idle)";
        try {
            const res = await window.ApiClient.login({
                email: document.getElementById("login-email").value.trim(),
                password: document.getElementById("login-password").value
            });
            window.ApiClient.setSession(res.data.token, res.data.user);
            currentUser = res.data.user;
            loginForm.reset();
            showToast(`Welcome back, ${currentUser.name}!`);
            renderRoleView();
        } catch (err) {
            showToast(err.message, "error");
        } finally {
            loginSubmitBtn.disabled = false;
            loginSubmitBtn.textContent = "Login";
        }
    });

    registerForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        registerSubmitBtn.disabled = true;
        registerSubmitBtn.textContent = "Creating account... (waking server if idle)";
        try {
            const res = await window.ApiClient.register({
                name: document.getElementById("reg-name").value.trim(),
                email: document.getElementById("reg-email").value.trim(),
                password: document.getElementById("reg-password").value,
                role: document.getElementById("reg-role").value
            });
            showToast(`Registered ${res.data.email} as ${res.data.role}. Please log in.`);
            document.getElementById("login-email").value = res.data.email;
            registerForm.reset();
            switchAuthTab("login");
        } catch (err) {
            showToast(err.message, "error");
        } finally {
            registerSubmitBtn.disabled = false;
            registerSubmitBtn.textContent = "Register";
        }
    });

    document.getElementById("logout-btn").addEventListener("click", () => {
        window.ApiClient.clearSession();
        currentUser = null;
        showToast("Logged out successfully.");
        renderRoleView();
    });

    document.getElementById("create-request-form").addEventListener("submit", async (e) => {
        e.preventDefault();
        const rawAmount = document.getElementById("req-amount").value;
        try {
            await window.ApiClient.createRequest({
                title: document.getElementById("req-title").value.trim(),
                category: document.getElementById("req-category").value,
                priority: document.getElementById("req-priority").value,
                amount: rawAmount ? Number(rawAmount) : null,
                description: document.getElementById("req-description").value.trim()
            });
            e.target.reset();
            showToast("Approval request submitted successfully!");
            loadCreatorRequests();
        } catch (err) {
            showToast(err.message, "error");
        }
    });

    creatorStatusFilter.addEventListener("change", loadCreatorRequests);
    document.getElementById("creator-refresh-btn").addEventListener("click", loadCreatorRequests);

    approverStatusFilter.addEventListener("change", loadApproverRequests);
    document.getElementById("approver-refresh-btn").addEventListener("click", loadApproverRequests);

    modalCancelBtn.addEventListener("click", closeDecisionModal);
    modalConfirmBtn.addEventListener("click", async () => {
        if (!pendingDecision) return;
        const { id, approve } = pendingDecision;
        const comment = modalComment.value.trim();
        try {
            await window.ApiClient.decideRequest(id, approve, comment);
            closeDecisionModal();
            showToast(`Request ${approve ? "approved" : "rejected"} successfully.`);
            loadApproverRequests();
        } catch (err) {
            showToast(err.message, "error");
        }
    });

    async function init() {
        checkBackendHealth();
        const token = window.ApiClient.getToken();
        if (token) {
            try {
                const me = await window.ApiClient.me();
                currentUser = me.data;
                window.ApiClient.setSession(token, currentUser);
            } catch {
                window.ApiClient.clearSession();
                currentUser = null;
            }
        }
        renderRoleView();
    }

    init();
})();
