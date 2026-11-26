import { ticketCategories, ticketPriorities } from "@/lib/ticketEnums";
import LabeledInput from "@/components/LabeledInput";
import EnumSelect from "@/components/EnumSelect";

export default function TicketForm({ heading, form, setForm, submitLabel, onSubmit, onCancel, loading }) {
    return (
        <form
            onSubmit={(e) => {
                e.preventDefault();
                onSubmit();
            }}
            className="rounded-2xl border border-gray-800 p-6"
        >
            <h2 className="text-lg font-semibold text-gray-100">{heading}</h2>

            <LabeledInput
                autoFocus
                label="Başlık"
                placeholder="Sorunu kısaca özetleyin"
                value={form.title}
                onChange={(title) => setForm({ ...form, title })}
            />
            <LabeledInput
                label="Açıklama"
                placeholder="Sorunu detaylı anlatın"
                multiline
                rows={5}
                value={form.description}
                onChange={(description) => setForm({ ...form, description })}
            />

            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                <EnumSelect
                    label="Kategori"
                    options={ticketCategories}
                    value={form.category}
                    onChange={(category) => setForm({ ...form, category })}
                />
                <EnumSelect
                    label="Öncelik"
                    options={ticketPriorities}
                    value={form.priority}
                    onChange={(priority) => setForm({ ...form, priority })}
                />
            </div>

            <div className="mt-4 flex gap-2">
                {onCancel && (
                    <button
                        type="button"
                        onClick={onCancel}
                        className="w-full cursor-pointer rounded-md bg-gray-800 py-2 text-sm font-medium text-white hover:bg-gray-700"
                    >
                        Vazgeç
                    </button>
                )}
                <button
                    type="submit"
                    disabled={loading}
                    className="w-full cursor-pointer rounded-md bg-blue-600 py-2 text-sm font-medium text-white hover:bg-blue-500 disabled:opacity-50"
                >
                    {submitLabel}
                </button>
            </div>
        </form>
    );
}
