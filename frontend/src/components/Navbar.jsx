import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Home, Search, QrCode, Bell, Megaphone, User, LogOutIcon, Settings } from "lucide-react";
import { useAccount } from "@/context/AccountContext";
import { routes } from "@/lib/routes";
import { apiFetch } from "@/lib/apiFetch";

const navItemClass =
    "flex flex-col items-center rounded-md px-3 py-1.5 text-[10px] hover:bg-gray-100 hover:text-gray-900";

export default function Navbar() {
    const { account, setAccount } = useAccount();
    const [query, setQuery] = useState("");
    const navigate = useNavigate();

    function handleSearch() {
    }

    async function handleLogout() {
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
        <header className="sticky top-0 h-16 z-50 border-b border-gray-800 bg-gray-950">
            <div className="mx-auto flex max-w-6xl items-center gap-4 px-4 py-2">
                {/* Logo */}
                <Link to={routes.home} className="shrink-0 text-xl font-bold text-gray-300">
                    Sufferlane
                </Link>

                {/* Arama */}
                <div className="relative w-full max-w-xs">
                    <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-gray-500" />
                    <input
                        type="text"
                        value={query}
                        onChange={(e) => setQuery(e.target.value)}
                        onKeyDown={(e) => e.key === "Enter" && handleSearch()}
                        placeholder="Salon veya kişi ara"
                        className="w-full rounded-md bg-gray-100 py-2 pl-9 pr-3 text-sm text-gray-900 outline-none focus:bg-white focus:ring-2 focus:ring-indigo-500"
                    />
                </div>

                {/* İkonlar */}
                <nav className="ml-auto flex items-center gap-1 text-gray-300">
                    <NavIcon to={routes.home} icon={<Home className="h-5 w-5" />} label="Ana Sayfa" />
                    <NavIcon icon={<QrCode className="h-5 w-5" />} label="Qr Okut" />
                    <NavIcon icon={<Bell className="h-5 w-5" />} label="Bildirimler" />
                    <NavIcon icon={<Megaphone className="h-5 w-5" />} label="Duyurular" />
                    <NavIcon to={account ? routes.profile(account.username) : undefined} icon={<User className="h-5 w-5" />} label="Profil" />
                    <NavIcon to={routes.profileEdit} icon={<Settings className="h-5 w-5" />} label="Ayarlar" />
                    <NavIcon onClick={handleLogout} icon={<LogOutIcon className="h-5 w-5" />} label="Çıkış yap" />
                </nav>
            </div>
        </header>
    );
}

// `to` verilirse Link, yoksa buton olarak render edilir (henüz sayfası olmayanlar / logout).
function NavIcon({ to, icon, label, onClick }) {
    const content = (
        <>
            {icon}
            <span className="mt-0.5">{label}</span>
        </>
    );

    if (to) {
        return (
            <Link to={to} onClick={onClick} className={navItemClass}>
                {content}
            </Link>
        );
    }

    return (
        <button type="button" onClick={onClick} className={`${navItemClass} cursor-pointer`}>
            {content}
        </button>
    );
}
