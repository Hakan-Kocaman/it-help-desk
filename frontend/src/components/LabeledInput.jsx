import { useRef } from "react";

export default function LabeledInput({
                                         label,
                                         value,
                                         onChange,
                                         onKeyDown,
                                         autoFocus = false,
                                         multiline = false,
                                         placeholder,
                                         rows = 3,
                                         type = "text",
                                         autoComplete,
                                     }) {
    const inputRef = useRef(null);

    return (
        <div
            onClick={() => inputRef.current?.focus()}
            className="my-4 cursor-text rounded-3xl border border-gray-500 px-7 py-4 transition-colors hover:border-gray-300 focus-within:border-gray-100"
        >
            <p className="mb-1 text-sm text-gray-400">{label}</p>

            {multiline ? (
                <textarea
                    autoFocus={autoFocus}
                    ref={inputRef}
                    rows={rows}
                    value={value}
                    placeholder={placeholder}
                    onChange={(e) => onChange(e.target.value)}
                    onKeyDown={onKeyDown}
                    className="w-full custom-scrollbar resize-none bg-transparent text-base text-white outline-none"
                />
            ) : (
                <input
                    autoFocus={autoFocus}
                    ref={inputRef}
                    type={type}
                    autoComplete={autoComplete}
                    value={value}
                    placeholder={placeholder}
                    onChange={(e) => onChange(e.target.value)}
                    onKeyDown={onKeyDown}
                    className="w-full bg-transparent text-base text-white outline-none"
                />
            )}
        </div>
    );
}
