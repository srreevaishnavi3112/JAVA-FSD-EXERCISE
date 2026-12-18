(function () {
    const TOKEN_KEY = "fsd17_jwt_token";
    const USER_KEY = "fsd17_user";

    function getToken() {
        return localStorage.getItem(TOKEN_KEY);
    }

    function setSession(token, user) {
        localStorage.setItem(TOKEN_KEY, token);
        localStorage.setItem(USER_KEY, JSON.stringify(user));
    }

    function clearSession() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
    }

    function getStoredUser() {
        const raw = localStorage.getItem(USER_KEY);
        if (!raw) return null;
        try {
            return JSON.parse(raw);
        } catch {
            return null;
        }
    }

    async function request(path, options = {}) {
        const baseUrl = window.AppConfig.getApiBaseUrl();
        const headers = { "Content-Type": "application/json", ...(options.headers || {}) };
        const token = getToken();
        if (token) {
            headers["Authorization"] = `Bearer ${token}`;
        }

        let res;
        try {
            res = await fetch(`${baseUrl}${path}`, {
                ...options,
                headers
            });
        } catch {
            throw new Error(`Cannot reach backend (${baseUrl}). If deployed on Render Free Tier, wait ~60s for the server to wake up and try again.`);
        }

        let payload = null;
        try {
            payload = await res.json();
        } catch {
            payload = null;
        }

        if (!res.ok) {
            if (res.status === 401 && path !== "/api/auth/login") {
                clearSession();
            }
            const fieldErrors = payload && payload.errors ? Object.values(payload.errors).join("; ") : "";
            const message = fieldErrors
                ? `${payload.message}: ${fieldErrors}`
                : (payload && payload.message) || `Request failed (${res.status})`;
            const err = new Error(message);
            err.status = res.status;
            throw err;
        }

        return payload;
    }

    window.ApiClient = {
        getToken,
        setSession,
        clearSession,
        getStoredUser,
        health: () => request("/api/health"),
        register: (body) => request("/api/auth/register", { method: "POST", body: JSON.stringify(body) }),
        login: (body) => request("/api/auth/login", { method: "POST", body: JSON.stringify(body) }),
        me: () => request("/api/auth/me"),
        createRequest: (body) => request("/api/requests", { method: "POST", body: JSON.stringify(body) }),
        getMyRequests: (status) => request(`/api/requests/my${status ? `?status=${encodeURIComponent(status)}` : ""}`),
        getApproverRequests: (status) => {
            if (status === "PENDING") return request("/api/requests/pending");
            return request(`/api/requests${status ? `?status=${encodeURIComponent(status)}` : ""}`);
        },
        decideRequest: (id, approve, comment) =>
            request(`/api/requests/${encodeURIComponent(id)}/${approve ? "approve" : "reject"}`, {
                method: "POST",
                body: JSON.stringify({ comment: comment || null })
            })
    };
})();
