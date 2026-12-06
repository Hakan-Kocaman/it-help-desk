import { Link } from "react-router-dom";
import { AlertCircle } from "lucide-react";
import { routes } from "@/lib/routes";

function Section({ title, children }) {
    return (
        <section className="space-y-3 rounded-2xl border border-gray-800 p-6">
            <h2 className="text-lg font-semibold text-gray-100">{title}</h2>
            <div className="space-y-2 text-sm leading-relaxed text-gray-400">{children}</div>
        </section>
    );
}

export default function WarningPage() {
    return (
        <main className="mx-auto max-w-3xl space-y-6 px-4 py-10">
            <div className="space-y-3">
                <Link to={routes.home} className="text-3xl font-bold text-gray-100">
                    IT Help Desk
                </Link>
                <div className="flex items-center gap-3">
                    <AlertCircle size={22} className="shrink-0 text-red-700" />
                    <h1 className="text-2xl font-semibold text-gray-100">Uyarı</h1>
                </div>
                <p className="text-sm text-gray-400">
                    Bu uygulama, Fatih Sultan Mehmet Vakıf Üniversitesi Bilgisayar Mühendisliği Bölümü BLM22441
                    Web Tasarımı ve Programlama dersi kapsamında hazırlanmış bir öğrenci dönem projesidir.
                </p>
            </div>

            <Section title="Gerçek bir hizmet değildir">
                <p>
                    Uygulama yalnızca eğitim ve gösterim amacıyla yayınlanmıştır. Herhangi bir şirketin, kurumun
                    veya üniversitenin resmi destek sistemi değildir; açılan talepler gerçek bir destek ekibine
                    ulaşmaz ve hiçbir talebe yanıt verilmesi, çözülmesi ya da hizmet sunulması taahhüt edilmez.
                </p>
                <p>Uygulama ticari değildir; ücret alınmaz, hiçbir ürün veya hizmet satılmaz.</p>
            </Section>

            <Section title="Garanti yoktur, sorumluluk kabul edilmez">
                <p>
                    Uygulama "olduğu gibi" sunulur. Kesintisiz, hatasız veya güvenli çalışacağına dair hiçbir
                    açık ya da örtülü garanti verilmez. Uygulama önceden haber verilmeksizin değiştirilebilir,
                    kapatılabilir ve tüm verileri silinebilir.
                </p>
                <p>
                    Uygulamanın kullanılmasından veya kullanılamamasından doğabilecek doğrudan ya da dolaylı
                    hiçbir zarardan, veri kaybından veya üçüncü kişilere aktarılan içerikten proje sahibi
                    sorumlu tutulamaz. Uygulamayı kullanan herkes bunu kendi sorumluluğunda yapar.
                </p>
            </Section>

            <Section title="Gerçek bilgi girmeyin">
                <p>
                    Kullanıcı adı olarak gerçek adınızı, T.C. kimlik numaranızı, e-posta adresinizi veya telefon
                    numaranızı kullanmayın. Başka bir sitede kullandığınız bir parolayı burada kullanmayın.
                    Taleplere ve mesajlara kişisel, sağlıkla ilgili, finansal veya gizli hiçbir bilgi yazmayın.
                    Lütfen yalnızca uydurma test verileri kullanın.
                </p>
                <p>
                    Kullanıcıların kendi istekleriyle girdiği içerikten içeriği giren kullanıcı sorumludur.
                    Hukuka aykırı içerik fark edildiğinde bildirim beklenmeksizin silinir.
                </p>
            </Section>

            <Section title="İşlenen veriler (KVKK aydınlatma)">
                <p>
                    6698 sayılı Kişisel Verilerin Korunması Kanunu kapsamında bilgilendirme amacıyla,
                    uygulamanın sakladığı veriler aşağıdadır:
                </p>
                <ul className="list-disc space-y-1 pl-5">
                    <li>Kullanıcı adı ve parolanın tek yönlü özeti (hash); parolanın kendisi saklanmaz.</li>
                    <li>Açılan talepler, mesajlar, durum değişiklikleri ve memnuniyet puanları.</li>
                    <li>Giriş denemelerinin zamanı ve başarılı olup olmadığı (kaba kuvvet saldırısına karşı koruma için).</li>
                    <li>
                        Oturumu sürdürmek için gerekli, JavaScript ile okunamayan (httpOnly) oturum çerezleri.
                        Reklam, analiz veya takip çerezi kullanılmaz.
                    </li>
                </ul>
                <p>
                    Veriler yalnızca uygulamanın çalışması ve dersin değerlendirilmesi için kullanılır; satılmaz,
                    reklam amacıyla kullanılmaz. Yeni bir talep açıldığında talebin numarası, başlığı, kategorisi
                    ve önceliği proje ekibinin Slack kanalına bildirim olarak gönderilir. Veriler bulut sunucusunda
                    (Amazon Web Services) barındırılır.
                </p>
                <p>
                    Ders değerlendirmesi tamamlandıktan sonra uygulama kapatılır ve veritabanındaki tüm veriler
                    silinir.                </p>
            </Section>

            <Section title="Marka ve üçüncü taraf hizmetler">
                <p>
                    Slack, Amazon Web Services ve sayfada geçen diğer ürün adları ilgili sahiplerinin markalarıdır.
                    Bu projenin söz konusu şirketlerle herhangi bir bağlantısı, ortaklığı veya onayı yoktur.
                    Ders ve üniversite adı yalnızca projenin hangi ders için hazırlandığını belirtmek amacıyla
                    anılmıştır; uygulama üniversitenin resmi bir hizmeti değildir.
                </p>
            </Section>

            <Link
                to={routes.home}
                className="inline-block rounded-md bg-blue-600 px-4 py-2 text-sm font-medium text-white hover:bg-blue-500"
            >
                Uygulamaya dön
            </Link>
        </main>
    );
}
