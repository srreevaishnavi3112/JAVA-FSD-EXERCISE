(function () {
    const STORAGE_KEY = "fsd17_api_base_url";
    const DEFAULT_URL = "http://localhost:8080";

    window.AppConfig = {
        getApiBaseUrl() {
            const configured = window.API_BASE_URL || localStorage.getItem(STORAGE_KEY) || DEFAULT_URL;
            return configured.replace(/\/+$/, "");
        },
        setApiBaseUrl(url) {
            const clean = (url || DEFAULT_URL).trim().replace(/\/+$/, "");
            localStorage.setItem(STORAGE_KEY, clean);
            return clean;
        }
    };
})();
