import { BACKEND_URL } from "@/config";
import { routes } from "@/lib/routes";

let refreshPromise = null;

async function refreshAccessToken() {
    if (!refreshPromise) {
        refreshPromise = fetch(BACKEND_URL + "api/auth/refresh", {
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

export async function apiFetch(url, method, data) {
    const isBodyMethod = method === "POST" || method === "PUT" || method === "DELETE";

    const buildOptions = () => ({
        method,
        credentials: "include",
        ...(isBodyMethod ? {
            body: JSON.stringify(data),
            headers: { "Content-Type": "application/json" },
        } : {}),
    });

    const res = await fetch(BACKEND_URL + url, buildOptions());

    if (res.status === 401) {
        const refreshed = await refreshAccessToken();

        if (refreshed) {
            return fetch(BACKEND_URL + url, buildOptions());
        }

        const path = window.location.pathname;
        if (path !== routes.login && path !== routes.register) {
            window.location.href = routes.login;
        }
        throw new Error("Session expired");
    }

    return res;
}
