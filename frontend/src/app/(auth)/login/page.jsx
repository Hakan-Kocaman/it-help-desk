import {useState} from "react";
import {apiFetch} from "../../../lib/apiFetch.js";

export default function LoginPage(){
    const error = useState("");
    const info = useState("");
    const loading = useState(false);
    const form = useState({username:"", password:""});

    const login = async() =>{
        setError("");
        setInfo("");
        setLoading(true);
        try {
            const res = await apiFetch("api/auth/login", "POST",form);
            if (res.ok){
                setInfo("Giriş başarılı, yönlendiriliyor...");

            }else{
                if (res.status === 429) {
                    setError("Üst üste başarısız denemelerden dolayı hesap bloke edildi.")
                }
                else if (res.status === 400) {
                    setError("Kullanıcı adı veya parola hatalı.")
                }
                else {
                    setError("Beklenmeyen bir hata oluştu.")
                }
            }

        }catch {
            setError("Beklenmeyen bir hata oluştu.")
        }
        finally {
            setLoading(false);

        }
    }
}