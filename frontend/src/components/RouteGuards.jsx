import { Navigate, Outlet } from "react-router-dom";
import { useAccount } from "@/context/AccountContext";
import { routes } from "@/lib/routes";
import Loading from "@/components/Loading";
import Navbar from "@/components/Navbar";

// Next.js proxy.js (middleware) yerine: oturum yoksa login'e yönlendirir.
export function ProtectedRoute() {
    const { account, loading } = useAccount();

    if (loading) return <Loading loading />;
    if (!account) return <Navigate to={routes.login} replace />;

    return (
        <>
            <Navbar />
            <main className="mx-auto max-w-6xl px-4 py-6">
                <Outlet />
            </main>
        </>
    );
}

// Oturum varken login/register sayfalarına girilirse home'a yönlendirir.
export function GuestRoute() {
    const { account, loading } = useAccount();

    if (loading) return <Loading loading />;
    if (account) return <Navigate to={routes.home} replace />;

    return <Outlet />;
}
