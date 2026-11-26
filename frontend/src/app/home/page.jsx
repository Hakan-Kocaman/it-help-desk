import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Plus, X } from "lucide-react";
import { apiFetch } from "@/lib/apiFetch";
import { routes } from "@/lib/routes";
import { useAccount } from "@/context/AccountContext";
import { validateTicket } from "@/lib/validation";
import ErrorBadge from "@/components/ErrorBadge";
import InfoBadge from "@/components/InfoBadge";
import Loading from "@/components/Loading";
import TicketForm from "@/components/TicketForm";
import { formatDate, ticketCategories, ticketPriorities, ticketStatuses } from "@/lib/ticketEnums";

const statusColors = {
    Open: "bg-blue-500/15 text-blue-300",
    InProgress: "bg-amber-500/15 text-amber-300",
    WaitingCustomer: "bg-purple-500/15 text-purple-300",
    Closed: "bg-gray-500/15 text-gray-400",
};

const priorityColors = {
    Low: "text-gray-400",
    Mid: "text-cyan-400",
    High: "text-orange-400",
    Urgent: "text-red-400",
};

const adminTabs = {
    assigned: { label: "Bana Atananlar", url: "api/home/assigned", empty: "Henüz atanmış talebiniz yok, atanmamış taleplere gözatın." },
    unassigned: { label: "Atanmamış", url: "api/home/unassigned", empty: "Açık talep yok." },
    all: { label: "Tümü", url: "api/home/all", empty: "Talep bulunmuyor." },
};

const emptyTicketForm = { title: "", description: "", category: "Other", priority: "Low" };

export default function HomePage() {
    const { account } = useAccount();
    const isAdmin = account?.role === "Admin";
    const navigate = useNavigate();

    const [error, setError] = useState("");
    const [info, setInfo] = useState("");
    const [loading, setLoading] = useState(false);
    const [tickets, setTickets] = useState([]);
    const [activeTab, setActiveTab] = useState("assigned");
    const [formOpen, setFormOpen] = useState(false);
    const [ticketForm, setTicketForm] = useState(emptyTicketForm);

    const fetchTickets = async (url, emptyMessage) => {
        setError("");
        setInfo("");
        setLoading(true);
        setTickets([]);
        try {
            const res = await apiFetch(url, "GET");
            if (res.ok) {
                const data = await res.json();
                setTickets(data);
                if (data.length === 0) setInfo(emptyMessage);
            } else {
                setError("Beklenmeyen bir hata oluştu.");
            }
        } catch {
            setError("Beklenmeyen bir hata oluştu.");
        } finally {
            setLoading(false);
        }
    };

    const createTicket = async () => {
        setError("");
        setInfo("");
        const validationError = validateTicket(ticketForm);
        if (validationError) {
            setError(validationError);
            return;
        }
        setLoading(true);
        try {
            const res = await apiFetch("api/home/ticket", "POST", ticketForm);
            if (res.ok) {
                const ticketNumber = await res.json();
                navigate(routes.ticket(ticketNumber));
            } else if (res.status === 400) {
                setError("Girilen bilgiler geçersiz.");
            } else {
                setError("Beklenmeyen bir hata oluştu.");
            }
        } catch {
            setError("Beklenmeyen bir hata oluştu.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        if (isAdmin) {
            fetchTickets(adminTabs[activeTab].url, adminTabs[activeTab].empty);
        } else {
            fetchTickets("api/home", "Henüz bir talebiniz yok.");
        }
    }, [isAdmin, activeTab]);

    function toggleForm() {
        setTicketForm(emptyTicketForm);
        setFormOpen(!formOpen);
    }

    return (
        <div className="space-y-4">
            {isAdmin ? (
                <div className="flex gap-2 border-b border-gray-800">
                    {Object.entries(adminTabs).map(([key, tab]) => (
                        <button
                            key={key}
                            type="button"
                            onClick={() => setActiveTab(key)}
                            className={`-mb-px cursor-pointer border-b-2 px-4 py-2 text-sm font-medium transition-colors ${
                                activeTab === key
                                    ? "border-white text-white"
                                    : "border-transparent text-gray-400 hover:text-gray-100"
                            }`}
                        >
                            {tab.label}
                        </button>
                    ))}
                </div>
            ) : (
                <div className="flex items-center justify-between gap-4">
                    <h2 className="text-lg font-semibold text-gray-100">Taleplerim</h2>
                    <button
                        type="button"
                        onClick={toggleForm}
                        className={`flex cursor-pointer items-center gap-1.5 rounded-md px-4 py-2 text-sm font-medium text-white ${
                            formOpen ? "bg-gray-800 hover:bg-gray-700" : "bg-blue-600 hover:bg-blue-500"
                        }`}
                    >
                        {formOpen ? <X className="h-4 w-4" /> : <Plus className="h-4 w-4" />}
                        {formOpen ? "Vazgeç" : "Talep Oluştur"}
                    </button>
                </div>
            )}

            {!isAdmin && formOpen && (
                <TicketForm
                    heading="Yeni Talep Oluştur"
                    submitLabel="Talep Oluştur"
                    form={ticketForm}
                    setForm={setTicketForm}
                    onSubmit={createTicket}
                    loading={loading}
                />
            )}

            <Loading loading={loading} />
            <ErrorBadge error={error} />
            <InfoBadge info={info} />

            <ul className="space-y-3">
                {tickets.map((ticket) => (
                    <li key={ticket.number}>
                        <Link
                            to={routes.ticket(ticket.number)}
                            className="block rounded-2xl border border-gray-800 p-4 transition-colors hover:border-gray-600 hover:bg-gray-900"
                        >
                            <div className="flex items-start justify-between gap-4">
                                <div className="min-w-0">
                                    <p className="truncate font-medium text-gray-100">{ticket.title}</p>
                                    <p className="mt-1 line-clamp-2 text-sm text-gray-400">{ticket.description}</p>
                                </div>
                                <span
                                    className={`shrink-0 rounded-full px-2.5 py-0.5 text-xs font-medium ${
                                        statusColors[ticket.status] ?? statusColors.Closed
                                    }`}
                                >
                                    {ticketStatuses[ticket.status] ?? ticket.status}
                                </span>
                            </div>

                            <div className="mt-3 flex flex-wrap items-center gap-x-4 gap-y-1 text-xs text-gray-500">
                                <span>#{ticket.number}</span>
                                <span className={priorityColors[ticket.priority]}>
                                    {ticketPriorities[ticket.priority] ?? ticket.priority}
                                </span>
                                <span>{ticketCategories[ticket.category] ?? ticket.category}</span>
                                <span className="ml-auto">{formatDate(ticket.createdAt)}</span>
                            </div>
                        </Link>
                    </li>
                ))}
            </ul>
        </div>
    );
}
