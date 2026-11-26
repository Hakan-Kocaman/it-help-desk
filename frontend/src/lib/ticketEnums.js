export const ticketCategories = {
    Account_Login: "Hesap / Giriş",
    Software: "Yazılım",
    Hardware: "Donanım",
    Network_Internet: "Ağ / İnternet",
    Billing_Payments: "Fatura / Ödeme",
    Other: "Diğer",
};

export const ticketPriorities = {
    Low: "Düşük",
    Mid: "Orta",
    High: "Yüksek",
    Urgent: "Acil",
};

export const ticketStatuses = {
    Open: "Açık",
    InProgress: "İşlemde",
    WaitingCustomer: "Müşteri Bekleniyor",
    Closed: "Kapalı",
};

export const formatDate = (value) => (new Date(value).toLocaleString("tr-TR"));
