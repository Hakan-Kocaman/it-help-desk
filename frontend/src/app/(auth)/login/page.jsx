import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { apiFetch } from "@/lib/apiFetch";
import { routes } from "@/lib/routes";
import { useAccount } from "@/context/AccountContext";
import ErrorBadge from "@/components/ErrorBadge";
import InfoBadge from "@/components/InfoBadge";
import Loading from "@/components/Loading";
import LabeledInput from "@/components/LabeledInput";
import { validateLogin } from "@/lib/validation";

export default function LoginPage() {
    const [error, setError] = useState("");
    const [info, setInfo] = useState("");
    const [loading, setLoading] = useState(false);
    const [form, setForm] = useState({ username: "", password: "" });
    const { loadAccount } = useAccount();
    const navigate = useNavigate();

    const login = async (e) => {
        e.preventDefault();
        setError("");
        setInfo("");
        const validationError = validateLogin(form);
        if (validationError) {
            setError(validationError);
            return;
        }
        setLoading(true);
        try {
            const res = await apiFetch("api/auth/login", "POST", form);
            if (res.ok) {
                setInfo("Giriş başarılı, yönlendiriliyor...");
                await loadAccount();
                navigate(routes.home, { replace: true });
            } else if (res.status === 429) {
                setError("Üst üste başarısız denemelerden dolayı hesap bloke edildi.");
            } else if (res.status === 400) {
                setError("Kullanıcı adı veya parola hatalı.");
            } else {
                setError("Beklenmeyen bir hata oluştu.");
            }
        } catch {
            setError("Beklenmeyen bir hata oluştu.");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="flex min-h-svh flex-col items-center justify-center gap-6 px-4">
            <span className="text-3xl font-bold text-gray-100">IT Help Desk</span>
            <form onSubmit={login} className="w-full max-w-sm space-y-4 rounded-2xl border border-gray-800 p-6">
                <h1 className="text-2xl font-semibold text-gray-100">Giriş yap</h1>

                <LabeledInput
                    autoFocus
                    label="Kullanıcı adı"
                    autoComplete="username"
                    value={form.username}
                    onChange={(username) => setForm({ ...form, username })}
                />
                <LabeledInput
                    label="Parola"
                    type="password"
                    autoComplete="current-password"
                    value={form.password}
                    onChange={(password) => setForm({ ...form, password })}
                />

                <button
                    type="submit"
                    disabled={loading}
                    className="w-full rounded-md cursor-pointer bg-blue-600 py-2 text-sm font-medium text-white hover:bg-blue-500 disabled:opacity-50"
                >
                    Giriş yap
                </button>

                <Loading loading={loading} />
                <ErrorBadge error={error} />
                <InfoBadge info={info} />

                <p className="text-sm text-gray-400">
                    Hesabın yok mu?{" "}
                    <Link to={routes.register} className="text-blue-400 hover:underline">
                        Kayıt ol
                    </Link>
                </p>
            </form>
        </div>
    );
}
