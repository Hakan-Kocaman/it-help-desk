import { Navigate, Outlet } from "react-router-dom";
import { useAccount } from "@/context/AccountContext";
import { routes } from "@/lib/routes";
import Loading from "@/components/Loading";
import Navbar from "@/components/Navbar";
import DemoBanner from "@/components/DemoBanner";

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

export function GuestRoute() {
    const { account, loading } = useAccount();

    if (loading) return <Loading loading />;
    if (account) return <Navigate to={routes.home} replace />;

    return (
        <>
            <DemoBanner />
            <Outlet />
        </>
    );
}
