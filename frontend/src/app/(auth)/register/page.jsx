import { useState } from "react";
import { Link } from "react-router-dom";
import { apiFetch } from "@/lib/apiFetch";
import { routes } from "@/lib/routes";
import ErrorBadge from "@/components/ErrorBadge";
import InfoBadge from "@/components/InfoBadge";
import Loading from "@/components/Loading";
import LabeledInput from "@/components/LabeledInput";
import { validateRegister } from "@/lib/validation";

export default function RegisterPage() {
    const [error, setError] = useState("");
    const [info, setInfo] = useState("");
    const [loading, setLoading] = useState(false);
    const [form, setForm] = useState({ username: "", password: "" });
    const [accepted, setAccepted] = useState(false);

    const register = async (e) => {
        e.preventDefault();
        setError("");
        setInfo("");
        if (!accepted) {
            setError("Devam etmek için uyarıyı kabul edin.");
            return;
        }
        const validationError = validateRegister(form);
        if (validationError) {
            setError(validationError);
            return;
        }
        setLoading(true);
        try {
            const res = await apiFetch("api/auth/register", "POST", form);
            if (res.ok) {
                setInfo("Kayıt başarılı, giriş yapın.");
                setForm({ username: "", password: "" });
            } else if (res.status === 409) {
                setError("Kullanıcı adı alınmış.");
            } else if (res.status === 400) {
                setError("Kullanıcı adı veya parola formatı geçersiz.");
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
            <form onSubmit={register} className="w-full max-w-sm space-y-4 rounded-2xl border border-gray-800 p-6">
                <h1 className="text-2xl font-semibold text-gray-100">Kayıt ol</h1>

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
                    autoComplete="new-password"
                    value={form.password}
                    onChange={(password) => setForm({ ...form, password })}
                />

                <label className="flex items-start gap-2 text-xs text-gray-400">
                    <input
                        type="checkbox"
                        required
                        checked={accepted}
                        onChange={(e) => setAccepted(e.target.checked)}
                        className="mt-0.5"
                    />
                    <span>
                        Bunun gerçek bir hizmet değil, bir öğrenci projesi olduğunu; gerçek kişisel bilgi veya başka
                        yerde kullandığım bir parolayı girmeyeceğimi ve verilerin bildirimsiz silinebileceğini
                        kabul ediyorum.{" "}
                        <Link to={routes.warning} target="_blank" className="text-blue-400 hover:underline">
                            Uyarıyı oku
                        </Link>
                    </span>
                </label>

                <button
                    type="submit"
                    disabled={loading}
                    className="w-full rounded-md bg-blue-600 py-2 text-sm font-medium text-white hover:bg-blue-500 cursor-pointer disabled:opacity-50"
                >
                    Kayıt ol
                </button>

                <Loading loading={loading} />
                <ErrorBadge error={error} />
                <InfoBadge info={info} />

                <p className="text-sm text-gray-400">
                    Zaten hesabın var mı?{" "}
                    <Link to={routes.login} className="text-blue-400 hover:underline">
                        Giriş yap
                    </Link>
                </p>
            </form>
        </div>
    );
}
