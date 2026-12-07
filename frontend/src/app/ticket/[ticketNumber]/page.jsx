import { useEffect, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { ArrowRight, Pencil, Trash2, UserCheck } from "lucide-react";
import { apiFetch } from "@/lib/apiFetch";
import { routes } from "@/lib/routes";
import { useAccount } from "@/context/AccountContext";
import { validateMessage, validateRating, validateStatus, validateTicket } from "@/lib/validation";
import { formatDate, ticketCategories, ticketPriorities, ticketStatuses } from "@/lib/ticketEnums";
import ErrorBadge from "@/components/ErrorBadge";
import InfoBadge from "@/components/InfoBadge";
import Loading from "@/components/Loading";
import LabeledInput from "@/components/LabeledInput";
import EnumSelect from "@/components/EnumSelect";
import TicketForm from "@/components/TicketForm";
// 5 saniyede bir poll
const POLLING_INTERVAL_MS = 5000;

export default function TicketPage() {
    const { ticketNumber } = useParams();
    const { account } = useAccount();
    const isAdmin = account?.role === "Admin";
    const navigate = useNavigate();

    const [error, setError] = useState("");
    const [info, setInfo] = useState("");
    const [loading, setLoading] = useState(false);

    const [ticket, setTicket] = useState(null);
    const [messages, setMessages] = useState([]);
    const [history, setHistory] = useState([]);
    const [isAssigned, setIsAssigned] = useState(false);

    const [editing, setEditing] = useState(false);
    const [editForm, setEditForm] = useState(null);
    const [messageContent, setMessageContent] = useState("");
    const chatRef = useRef(null);
    const stickToBottom = useRef(true);
    const [rating, setRating] = useState({ score: 0, comment: "" });
    const [rated, setRated] = useState(false);
    const [myRating, setMyRating] = useState(null);
    const [newStatus, setNewStatus] = useState("");

    const refreshTicket = async () => {
        if (document.hidden) return;
        try {
            const res = await apiFetch(`api/ticket/${ticketNumber}`, "GET");
            if (res.ok) {
                const data = await res.json();
                setTicket(data.ticketViewTransfer);
                setMessages([...data.messages].reverse());
            }
        } catch {
            return;
        }
    };

    const fetchTicket = async () => {
        setError("");
        setInfo("");
        setLoading(true);
        try {
            const res = await apiFetch(`api/ticket/${ticketNumber}`, "GET");
            if (res.ok) {
                const data = await res.json();
                setTicket(data.ticketViewTransfer);
                setMessages([...data.messages].reverse());
            } else if (res.status === 404) {
                setError("Talep bulunamadı.");
            } else {
                setError("Beklenmeyen bir hata oluştu.");
            }
        } catch {
            setError("Beklenmeyen bir hata oluştu.");
        } finally {
            setLoading(false);
        }
    };

    const sendMessage = async () => {
        setError("");
        setInfo("");
        const validationError = validateMessage(messageContent);
        if (validationError) {
            setError(validationError);
            return;
        }
        setLoading(true);
        try {
            const res = await apiFetch(`api/ticket/${ticketNumber}/message`, "POST", { content: messageContent.trim() });
            if (res.ok) {
                setMessageContent("");
                stickToBottom.current = true;
                await fetchTicket();
            } else if (res.status === 410) {
                setError("Talep kapatıldığı için mesaj gönderilemez.");
            } else {
                setError("Beklenmeyen bir hata oluştu.");
            }
        } catch {
            setError("Beklenmeyen bir hata oluştu.");
        } finally {
            setLoading(false);
        }
    };

    const editTicket = async () => {
        setError("");
        setInfo("");
        const validationError = validateTicket(editForm);
        if (validationError) {
            setError(validationError);
            return;
        }
        setLoading(true);
        try {
            const res = await apiFetch(`api/ticket/${ticketNumber}`, "PUT", editForm);
            if (res.ok) {
                setEditing(false);
                await fetchTicket();
                setInfo("Talep güncellendi.");
            } else if (res.status === 400) {
                setError("Talep düzenlenemedi. Sadece açık talepler düzenlenebilir.");
            } else {
                setError("Beklenmeyen bir hata oluştu.");
            }
        } catch {
            setError("Beklenmeyen bir hata oluştu.");
        } finally {
            setLoading(false);
        }
    };

    
    const deleteTicket = async () => {
        if (!window.confirm("Talep silinecek. Emin misiniz?")) return;
        setError("");
        setInfo("");
        setLoading(true);
        try {
            const res = await apiFetch(`api/ticket/${ticketNumber}`, "DELETE");
            if (res.ok) {
                navigate(routes.home, { replace: true });
            } else if (res.status === 400) {
                setError("Talep silinemez. Sadece açık talepler silinebilir.");
            } else {
                setError("Beklenmeyen bir hata oluştu.");
            }
        } catch {
            setError("Beklenmeyen bir hata oluştu.");
        } finally {
            setLoading(false);
        }
    };

    const fetchRating = async () => {
        try {
            const res = await apiFetch(`api/ticket/${ticketNumber}/rating`, "GET");
            if (res.ok) {
                setMyRating(await res.json());
                setRated(true);
            } else {
                setMyRating(null);
            }
        } catch {
            setMyRating(null);
        }
    };

    const rateTicket = async () => {
        setError("");
        setInfo("");
        const validationError = validateRating(rating);
        if (validationError) {
            setError(validationError);
            return;
        }
        setLoading(true);
        try {
            const res = await apiFetch(`api/ticket/${ticketNumber}/rate`, "POST", rating);
            if (res.ok) {
                setRated(true);
                setMyRating({ score: rating.score, comment: rating.comment });
                setInfo("Değerlendirmeniz için teşekkürler.");
            } else if (res.status === 409) {
                setRated(true);
                setInfo("Bu talebi daha önce değerlendirdiniz.");
                fetchRating();
            } else if (res.status === 400) {
                setError("Talep değerlendirilemez. Sadece kapatılmış talepler değerlendirilebilir.");
            } else {
                setError("Beklenmeyen bir hata oluştu.");
            }
        } catch {
            setError("Beklenmeyen bir hata oluştu.");
        } finally {
            setLoading(false);
        }
    };

    const fetchHistory = async () => {
        try {
            const res = await apiFetch(`api/ticket/${ticketNumber}/history`, "GET");
            if (res.ok) {
                const data = await res.json();
                setHistory(data);
                setIsAssigned(true);
            } else {
                setHistory([]);
                setIsAssigned(false);
            }
        } catch {
            setError("Beklenmeyen bir hata oluştu.");
        }
    };

    const assignTicket = async () => {
        setError("");
        setInfo("");
        setLoading(true);
        try {
            const res = await apiFetch(`api/ticket/${ticketNumber}/assign`, "PATCH");
            if (res.ok) {
                await fetchTicket();
                await fetchHistory();
                setInfo("Talep size atandı.");
            } else if (res.status === 403) {
                setError("Bu talep başka bir admine atanmış.");
            } else {
                setError("Beklenmeyen bir hata oluştu.");
            }
        } catch {
            setError("Beklenmeyen bir hata oluştu.");
        } finally {
            setLoading(false);
        }
    };

    const changeStatus = async (status) => {
        setError("");
        setInfo("");
        const validationError = validateStatus(status);
        if (validationError) {
            setError(validationError);
            return;
        }
        if (status === "Closed" && !window.confirm("Talep kapatılacak. Bu işlem geri alınamaz. Emin misiniz?")) return;
        setLoading(true);
        try {
            const res = await apiFetch(`api/ticket/${ticketNumber}/status`, "PATCH", status);
            if (res.ok) {
                setNewStatus("");
                await fetchTicket();
                await fetchHistory();
                setInfo("Durum güncellendi.");
            } else if (res.status === 400) {
                setError("Bu durum değişikliği yapılamaz.");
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
        fetchTicket();
        if (isAdmin) fetchHistory();
    }, [ticketNumber, isAdmin]);

    useEffect(() => {
        if (!isAdmin && ticket?.status === "Closed") fetchRating();
    }, [ticketNumber, isAdmin, ticket?.status]);

    useEffect(() => {
        const interval = setInterval(refreshTicket, POLLING_INTERVAL_MS);
        return () => clearInterval(interval);
    }, [ticketNumber]);

    useEffect(() => {
        if (chatRef.current && stickToBottom.current) {
            chatRef.current.scrollTop = chatRef.current.scrollHeight;
        }
    }, [messages]);

    function handleChatScroll() {
        const box = chatRef.current;
        stickToBottom.current = box.scrollHeight - box.scrollTop - box.clientHeight < 40;
    }

    function startEditing() {
        setEditForm({
            title: ticket.title,
            description: ticket.description,
            category: ticket.category,
            priority: ticket.priority,
        });
        setEditing(true);
    }

    if (!ticket) {
        return (
            <div className="space-y-4">
                <Loading loading={loading} />
                <ErrorBadge error={error} />
            </div>
        );
    }

    const isOpen = ticket.status === "Open";
    const isClosed = ticket.status === "Closed";
    const canEdit = !isAdmin && isOpen;
    const canMessage = !isClosed && (!isAdmin || isAssigned);

    const statusOptions = Object.fromEntries(
        Object.entries(ticketStatuses).filter(([key]) => key !== "Open")
    );
    const selectedStatus = newStatus in statusOptions ? newStatus : ticket.status;

    return (
        <div className="space-y-6">
            <Loading loading={loading} />
            <ErrorBadge error={error} />
            <InfoBadge info={info} />

            <div className="grid gap-6 lg:grid-cols-[1fr_20rem]">
                <div className="space-y-6">
                    {editing ? (
                        <TicketForm
                            heading="Talebi Düzenle"
                            submitLabel="Kaydet"
                            form={editForm}
                            setForm={setEditForm}
                            onSubmit={editTicket}
                            onCancel={() => setEditing(false)}
                            loading={loading}
                        />
                    ) : (
                        <section className="space-y-4 rounded-2xl border border-gray-800 p-6">
                            <div className="flex items-start justify-between gap-4">
                                <div className="min-w-0">
                                    <p className="text-sm text-gray-500">#{ticket.number}</p>
                                    <h1 className="break-words text-2xl font-semibold text-gray-100">{ticket.title}</h1>
                                </div>
                                {canEdit && (
                                    <div className="flex shrink-0 gap-1">
                                        <button
                                            type="button"
                                            onClick={startEditing}
                                            aria-label="Düzenle"
                                            title="Düzenle"
                                            className="cursor-pointer rounded-md p-2 text-gray-400 hover:bg-gray-900 hover:text-white"
                                        >
                                            <Pencil className="h-4 w-4" />
                                        </button>
                                        <button
                                            type="button"
                                            onClick={deleteTicket}
                                            aria-label="Sil"
                                            title="Sil"
                                            className="cursor-pointer rounded-md p-2 text-gray-400 hover:bg-gray-900 hover:text-red-400"
                                        >
                                            <Trash2 className="h-4 w-4" />
                                        </button>
                                    </div>
                                )}
                            </div>
                            <p className="whitespace-pre-wrap break-words text-gray-300">{ticket.description}</p>
                        </section>
                    )}

                    {!isAdmin && isClosed && !rated && (
                        <form
                            onSubmit={(e) => {
                                e.preventDefault();
                                rateTicket();
                            }}
                            className="rounded-2xl border border-gray-800 p-6"
                        >
                            <h2 className="text-lg font-semibold text-gray-100">Talebi Değerlendir</h2>
                            <div className="mt-4 flex gap-2">
                                {[1, 2, 3, 4, 5].map((score) => (
                                    <button
                                        key={score}
                                        type="button"
                                        onClick={() => setRating({ ...rating, score })}
                                        className={`h-10 w-10 cursor-pointer rounded-md text-sm font-medium text-white ${
                                            rating.score === score ? "bg-blue-600" : "bg-gray-800 hover:bg-gray-700"
                                        }`}
                                    >
                                        {score}
                                    </button>
                                ))}
                            </div>

                            <LabeledInput
                                label="Yorum (isteğe bağlı)"
                                multiline
                                rows={3}
                                value={rating.comment}
                                onChange={(comment) => setRating({ ...rating, comment })}
                            />

                            <button
                                type="submit"
                                disabled={loading || rating.score < 1}
                                className="w-full cursor-pointer rounded-md bg-blue-600 py-2 text-sm font-medium text-white hover:bg-blue-500 disabled:cursor-not-allowed disabled:opacity-50"
                            >
                                Gönder
                            </button>
                        </form>
                    )}

                    {!isAdmin && isClosed && myRating && (
                        <section className="rounded-2xl border border-gray-800 p-6">
                            <h2 className="text-lg font-semibold text-gray-100">Değerlendirmeniz</h2>
                            <div className="mt-4 flex gap-2">
                                {[1, 2, 3, 4, 5].map((score) => (
                                    <span
                                        key={score}
                                        className={`flex h-10 w-10 items-center justify-center rounded-md text-sm font-medium text-white ${
                                            myRating.score === score ? "bg-blue-600" : "bg-gray-800 text-gray-500"
                                        }`}
                                    >
                                        {score}
                                    </span>
                                ))}
                            </div>
                            {myRating.comment && (
                                <p className="mt-4 whitespace-pre-wrap break-words text-gray-300">{myRating.comment}</p>
                            )}
                        </section>
                    )}

                    <section className="flex h-[44rem] flex-col rounded-2xl border border-gray-800">
                        <h2 className="border-b border-gray-800 px-6 py-4 text-lg font-semibold text-gray-100">
                            Mesajlar
                        </h2>

                        <div
                            ref={chatRef}
                            onScroll={handleChatScroll}
                            className="flex-1 space-y-4 overflow-y-auto px-4 py-4"
                        >
                            {messages.length === 0 && (
                                <p className="flex h-full items-center justify-center text-sm text-gray-500">
                                    Bu talepte henüz mesaj yok.
                                </p>
                            )}

                            {messages.map((message, i) => {
                                const isOwn = message.senderName === account?.username;
                                return (
                                    <div key={i} className={`flex flex-col ${isOwn ? "items-end" : "items-start"}`}>
                                        {!isOwn && (
                                            <span className="mb-1 px-1 text-xs font-medium text-gray-400">
                                                {message.senderName}
                                            </span>
                                        )}
                                        <p
                                            className={`max-w-[75%] whitespace-pre-wrap break-words rounded-2xl px-4 py-2 text-sm ${
                                                isOwn
                                                    ? "rounded-br-sm bg-blue-600 text-white"
                                                    : "rounded-bl-sm bg-gray-800 text-gray-100"
                                            }`}
                                        >
                                            {message.content}
                                        </p>
                                        <span className="mt-1 px-1 text-[11px] text-gray-500">
                                            {formatDate(message.createdAt)}
                                        </span>
                                    </div>
                                );
                            })}
                        </div>

                        <div className="border-t border-gray-800 px-4 py-2">
                            {canMessage && (
                                <form
                                    onSubmit={(e) => {
                                        e.preventDefault();
                                        sendMessage();
                                    }}
                                    className="flex items-center gap-3"
                                >
                                    <div className="flex-1">
                                        <LabeledInput
                                            label="Mesaj"
                                            placeholder="Mesajınızı yazın..."
                                            multiline
                                            rows={2}
                                            value={messageContent}
                                            onChange={setMessageContent}
                                            onKeyDown={(e) => {
                                                if (e.key === "Enter") {
                                                    e.preventDefault();
                                                    sendMessage();
                                                }
                                            }}
                                        />
                                    </div>
                                    <button
                                        type="submit"
                                        disabled={loading || !messageContent.trim()}
                                        className="cursor-pointer rounded-md bg-blue-600 px-5 py-2 text-sm font-medium text-white hover:bg-blue-500 disabled:cursor-not-allowed disabled:opacity-50"
                                    >
                                        Gönder
                                    </button>
                                </form>
                            )}
                            {isClosed && (
                                <p className="py-3 text-center text-sm text-gray-500">
                                    Talep kapatıldı, yeni mesaj gönderilemez.
                                </p>
                            )}
                            {!isClosed && isAdmin && !isAssigned && (
                                <p className="py-3 text-center text-sm text-gray-500">
                                    Mesaj gönderebilmek için talebi üstlenmelisiniz.
                                </p>
                            )}
                        </div>
                    </section>
                </div>

                <aside className="space-y-6">
                    <section className="space-y-3 rounded-2xl border border-gray-800 p-6 text-sm">
                        <h2 className="text-lg font-semibold text-gray-100">Detaylar</h2>
                        <Detail label="Durum" value={ticketStatuses[ticket.status] ?? ticket.status} />
                        <Detail label="Öncelik" value={ticketPriorities[ticket.priority] ?? ticket.priority} />
                        <Detail label="Kategori" value={ticketCategories[ticket.category] ?? ticket.category} />
                        <Detail label="Oluşturuldu" value={formatDate(ticket.createdAt)} />
                        <Detail label="Güncellendi" value={formatDate(ticket.updatedAt)} />
                        {ticket.closedAt && <Detail label="Kapandı" value={formatDate(ticket.closedAt)} />}
                    </section>

                    {isAdmin && (
                        <section className="space-y-4 rounded-2xl border border-gray-800 p-6">
                            <h2 className="text-lg font-semibold text-gray-100">Yönetim</h2>

                            {!isAssigned && isOpen && (
                                <button
                                    type="button"
                                    onClick={assignTicket}
                                    disabled={loading}
                                    className="flex w-full cursor-pointer items-center justify-center gap-2 rounded-md bg-blue-600 py-2 text-sm font-medium text-white hover:bg-blue-500 disabled:opacity-50"
                                >
                                    <UserCheck className="h-4 w-4" />
                                    Talebi Üstlen
                                </button>
                            )}

                            {!isAssigned && !isOpen && (
                                <InfoBadge info="Bu talep başka bir yetkiliye atanmış. Sadece görüntüleyebilirsiniz." />
                            )}

                            {isAssigned && !isClosed && (
                                <div className="space-y-3">
                                    <EnumSelect
                                        label="Yeni durum"
                                        options={statusOptions}
                                        value={selectedStatus}
                                        onChange={setNewStatus}
                                    />
                                    <button
                                        type="button"
                                        onClick={() => changeStatus(selectedStatus)}
                                        disabled={loading || selectedStatus === ticket.status}
                                        className="w-full cursor-pointer rounded-md bg-blue-600 py-2 text-sm font-medium text-white hover:bg-blue-500 disabled:cursor-not-allowed disabled:opacity-50"
                                    >
                                        Durumu Güncelle
                                    </button>
                                </div>
                            )}

                            {isAssigned && isClosed && <InfoBadge info="Talep kapatıldı, durum artık değiştirilemez." />}

                            {isAssigned && (
                                <div>
                                    <h3 className="mb-2 text-sm font-medium text-gray-400">Durum Geçmişi</h3>
                                    {history.length === 0 ? (
                                        <p className="text-sm text-gray-500">Henüz durum değişikliği yok.</p>
                                    ) : (
                                        <ul className="space-y-1.5">
                                            {history.map((item, i) => (
                                                <li key={i} className="flex flex-wrap items-center gap-2 text-sm text-gray-300">
                                                    <span>{ticketStatuses[item.oldStatus] ?? item.oldStatus}</span>
                                                    <ArrowRight className="h-3.5 w-3.5 text-gray-500" />
                                                    <span className="font-medium text-gray-100">
                                                        {ticketStatuses[item.newStatus] ?? item.newStatus}
                                                    </span>
                                                    <span className="ml-auto text-xs text-gray-500">
                                                        {formatDate(item.createdAt)}
                                                    </span>
                                                </li>
                                            ))}
                                        </ul>
                                    )}
                                </div>
                            )}
                        </section>
                    )}
                </aside>
            </div>
        </div>
    );
}

function Detail({ label, value }) {
    return (
        <div className="flex justify-between gap-4">
            <span className="text-gray-500">{label}</span>
            <span className="text-right text-gray-200">{value}</span>
        </div>
    );
}
