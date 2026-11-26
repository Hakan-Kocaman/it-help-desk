import { useEffect, useRef, useState } from "react";
import { Link, NavLink, useNavigate } from "react-router-dom";
import { Activity, ChevronDown, LogOut } from "lucide-react";
import { useAccount } from "@/context/AccountContext";
import { routes } from "@/lib/routes";
import { apiFetch } from "@/lib/apiFetch";
export default function Navbar() {
    const { account, setAccount } = useAccount();
    const navigate = useNavigate();
    const [menuOpen, setMenuOpen] = useState(false);
    const menuRef = useRef(null);
    const isAdmin = account?.role === "Admin";

    

    async function openActivity(e) {
        e.preventDefault();
        setMenuOpen(false);
        try {
            await apiFetch("api/auth", "GET");
            window.location.href = routes.activity;
        } catch (err) {
            console.error(err);
        }
    }

    async function handleLogout() {
        setMenuOpen(false);
        try {
            await apiFetch("api/auth/logout", "POST");
        } catch (err) {
            console.error(err);
        } finally {
            setAccount(null);
            navigate(routes.login, { replace: true });
        }
    }

    return (
        <header className="sticky top-0 z-50 h-16 border-b border-gray-800 bg-gray-950">
            <div className="mx-auto grid h-full max-w-6xl grid-cols-[1fr_auto_1fr] items-center gap-6 px-4">
                <Link to={routes.home} className="justify-self-start text-xl font-bold text-gray-100">
                    IT Help Desk
                </Link>

                <nav className="flex h-full items-stretch justify-center self-stretch">
                    <NavLink
                        to={routes.home}
                        end
                        className={({ isActive }) =>
                            `flex min-w-40 items-center justify-center border-b-2 px-6 text-lg font-semibold uppercase tracking-wider transition-colors ${
                                isActive
                                    ? "border-white text-white"
                                    : "border-transparent text-gray-400 hover:text-gray-100"
                            }`
                        }
                    >
                        {isAdmin ? "Talepler" : "Taleplerim"}
                    </NavLink>
                </nav>

                <div ref={menuRef} className="relative flex justify-end">
                    <button
                        type="button"
                        onClick={() => setMenuOpen((open) => !open)}
                        aria-haspopup="menu"
                        aria-expanded={menuOpen}
                        className="flex cursor-pointer items-center gap-1.5 rounded-md px-3 py-1.5 text-sm text-gray-300 transition-colors hover:bg-gray-900 hover:text-white"
                    >
                        {account?.username}
                        <ChevronDown className={`h-4 w-4  ${menuOpen ? "rotate-180" : ""}`} />
                    </button>

                    {menuOpen && (
                        <div
                            role="menu"
                            className="absolute right-0 top-full mt-2 w-48 overflow-hidden rounded-xl border border-gray-800 bg-gray-950 py-1 shadow-lg"
                        >
                            {isAdmin && (
                                <a
                                    href={routes.activity}
                                    role="menuitem"
                                    onClick={openActivity}
                                    className="flex items-center gap-2 px-4 py-2 text-sm text-gray-300 hover:bg-gray-900 hover:text-white"
                                >
                                    <Activity className="h-4 w-4" />
                                    Aktivite
                                </a>
                            )}
                            <button
                                type="button"
                                role="menuitem"
                                onClick={handleLogout}
                                className="flex w-full cursor-pointer items-center gap-2 px-4 py-2 text-sm text-gray-300 hover:bg-gray-900 hover:text-red-400"
                            >
                                <LogOut className="h-4 w-4" />
                                Çıkış yap
                            </button>
                        </div>
                    )}
                </div>
            </div>
        </header>
    );
}
