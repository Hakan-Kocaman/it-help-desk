// Vite sadece VITE_ ile başlayan env değişkenlerini istemciye açar.
// Tanımlı değilse "/" kullanılır: istekler vite.config.js'teki /api proxy'si üzerinden gider.
export const BACKEND_URL = import.meta.env.VITE_BACKEND_URL ?? "/";
