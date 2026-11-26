import { routes } from "@/lib/routes";

let refreshPromise = null;

const toAbsolute = (url) => (url.startsWith("/") ? url : "/" + url);

async function refreshAccessToken() {
    if (!refreshPromise) {
        refreshPromise = fetch("/api/auth/refresh", {
            method: "POST",
            credentials: "include",
        })
            .then((res) => res.ok)
            .catch((err) => {
                console.error("REFRESH ERROR:", err);
                return false;
            })
            .finally(() => {
                refreshPromise = null;
            });
    }

    return refreshPromise;
}

export async function apiFetch(url, method = "GET", data, options = {}) {
    const fullUrl = toAbsolute(url);
    const hasBody = data !== undefined && method !== "GET";

    const buildOptions = () => ({
        method,
        credentials: "include",
        ...(hasBody ? {
            body: options.text ? String(data) : JSON.stringify(data),
            headers: { "Content-Type": options.text ? "text/plain;charset=UTF-8" : "application/json" },
        } : {}),
    });

    const res = await fetch(fullUrl, buildOptions());

    if (res.status === 401) {
        const refreshed = await refreshAccessToken();

        if (refreshed) {
            return fetch(fullUrl, buildOptions());
        }

        const path = window.location.pathname;
        if (path !== routes.login && path !== routes.register) {
            window.location.href = routes.login;
        }
        throw new Error("Session expired");
    }

    return res;
}
