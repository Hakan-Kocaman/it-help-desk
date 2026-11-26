import { PASSWORD, USERNAME } from "@/lib/regexPatterns";
import { ticketCategories, ticketPriorities, ticketStatuses } from "@/lib/ticketEnums";

const isBlank = (value) => !value || !value.trim();

export function validateRegister({ username, password }) {
    if (isBlank(username) || isBlank(password)) return "Kullanıcı adı ve parola boş bırakılamaz.";
    if (!USERNAME.test(username.trim()))
        return "Kullanıcı adı 3-30 karakter olmalı ve sadece harf, rakam ve alt çizgi (_) içermeli.";
    if (!PASSWORD.test(password.trim()))
        return "Parola 8-64 karakter olmalı ve en az bir harf ile bir rakam içermeli.";
    return "";
}

export function validateLogin({ username, password }) {
    if (isBlank(username) || isBlank(password)) return "Kullanıcı adı ve parola boş bırakılamaz.";
    if (!USERNAME.test(username.trim()) || !PASSWORD.test(password.trim()))
        return "Kullanıcı adı veya parola hatalı.";
    return "";
}

export function validateTicket({ title, description, category, priority }) {
    if (isBlank(title)) return "Başlık boş bırakılamaz.";
    if (title.length > 100) return "Başlık en fazla 100 karakter olabilir.";
    if (isBlank(description)) return "Açıklama boş bırakılamaz.";
    if (description.length > 2000) return "Açıklama en fazla 2000 karakter olabilir.";
    if (!(category in ticketCategories)) return "Kategori seçiniz.";
    if (!(priority in ticketPriorities)) return "Öncelik seçiniz.";
    return "";
}

export function validateRating({ score, comment }) {
    if (!Number.isInteger(score) || score < 1 || score > 5) return "Lütfen 1-5 arası bir puan seçin.";
    if (comment && comment.length > 500) return "Yorum en fazla 500 karakter olabilir.";
    return "";
}

export function validateMessage(content) {
    if (isBlank(content)) return "Mesaj boş bırakılamaz.";
    if (content.length > 500) return "Mesaj en fazla 500 karakter olabilir.";
    return "";
}

export function validateStatus(status) {
    if (!(status in ticketStatuses)) return "Durum seçiniz.";
    if (status === "Open") return "Talep tekrar açık duruma alınamaz.";
    return "";
}
