(function () {
    const STORAGE_KEY = "fsd17_api_base_url";
    const isLocal = ["localhost", "127.0.0.1", ""].includes(window.location.hostname);
    const DEFAULT_URL = isLocal
        ? "http://localhost:8080"
        : "https://fsd17-approval-workflow-api.onrender.com";

    window.AppConfig = {
        getApiBaseUrl() {
            const saved = localStorage.getItem(STORAGE_KEY);
            const validSaved = saved && (isLocal || !/^https?:\/\/(localhost|127\.0\.0\.1)(:|\/|$)/i.test(saved))
                ? saved
                : null;
            const configured = window.API_BASE_URL || validSaved || DEFAULT_URL;
            return configured.replace(/\/+$/, "");
        },
        setApiBaseUrl(url) {
            const clean = (url || DEFAULT_URL).trim().replace(/\/+$/, "");
            localStorage.setItem(STORAGE_KEY, clean);
            return clean;
        }
    };
})();
