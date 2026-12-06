import { Link } from "react-router-dom";
import { Info } from "lucide-react";
import { routes } from "@/lib/routes";

export default function DemoBanner() {
    return (
        <div role="note" className="border-b border-gray-800 bg-gray-950 px-4 py-2">
            <div className="mx-auto flex max-w-6xl items-center justify-center gap-2 text-center text-xs text-gray-400 sm:text-sm">
                <Info size={16} className="shrink-0 text-cyan-700" />
                <p>
                    <span className="font-medium text-gray-200">Öğrenci projesidir, gerçek bir hizmet değildir.</span>{" "}
                    Gerçek kişisel bilgi veya başka yerde kullandığınız bir parola girmeyin.{" "}
                    <Link to={routes.warning} className="text-blue-400 hover:underline">
                        Uyarı
                    </Link>
                </p>
            </div>
        </div>
    );
}
