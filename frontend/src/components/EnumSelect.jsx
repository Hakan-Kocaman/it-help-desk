export default function EnumSelect({ label, options, value, onChange }) {
    return (
        <label className="block rounded-3xl border border-gray-500 px-7 py-4 transition-colors hover:border-gray-300 ">
            <span className="mb-1 block text-sm text-gray-400">{label}</span>
            <select
                value={value}
                onChange={(e) => onChange(e.target.value)}
                className="w-full cursor-pointer bg-transparent text-white outline-none"
            >
                {Object.entries(options).map(([key, text]) => (
                    <option key={key} value={key} className="bg-gray-900">
                        {text}
                    </option>
                ))}
            </select>
        </label>
    );
}
