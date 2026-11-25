import { createContext, useCallback, useContext, useEffect, useState } from "react";
import { apiFetch } from "@/lib/apiFetch";

const AccountContext = createContext(null);

export default function AccountProvider({ children }) {
    const [account, setAccount] = useState(null);
    const [loading, setLoading] = useState(true);

    const reloadAccount = useCallback(async () => {
        setLoading(true);
        try {
            const res = await apiFetch("api/auth", "GET");
            if (res.ok) {
                const data = await res.json();
                setAccount({ username: data.username, role: data.role });
            } else {
                setAccount(null);
            }
        } catch (err) {
            console.log(err);
            setAccount(null);
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        reloadAccount();
    }, [reloadAccount]);

    return (
        <AccountContext.Provider value={{ account, setAccount, loading, reloadAccount }}>
            {children}
        </AccountContext.Provider>
    );
}

export function useAccount() {
    const context = useContext(AccountContext);
    if (!context) {
        throw new Error("useAccount must be used within AccountProvider");
    }
    return context;
}
