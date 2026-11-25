import { Info } from "lucide-react";


export default function InfoBadge({ info }) {
    if (!info) return null;

    return (
        <div className="rounded-2xl border border-gray-800  p-4">
            <div className="flex items-start gap-3">
                <Info
                    size={18}
                    className="shrink-0 text-cyan-700"
                />

                <p className="text-sm text-gray-200">
                    {info}
                </p>
            </div>
        </div>
    );
}