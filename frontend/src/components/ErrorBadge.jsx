import { AlertCircle } from "lucide-react";


export default function ErrorBadge({ error }) {
    if (!error) return null;

    return (
        <div className="rounded-2xl border border-gray-800 p-4">
            <div className="flex items-start gap-3">
                <AlertCircle
                    size={18}
                    className="shrink-0 text-red-700"
                />

                <p className="text-sm text-gray-200">
                    {error}
                </p>
            </div>
        </div>
    );
}