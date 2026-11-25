import {useEffect, useState} from "react";
import {apiFetch} from "../../../lib/apiFetch.js";

export default function RegisterPage() {
    const [error, setError] = useState("");
    const [info, setInfo] = useState("");
    const [loading, setLoading] = useState(false);
    const [form, setForm] = useState({username:"", password:""});

    const register = async() =>{
        setError("");
        setInfo("");
        setLoading(true);
        try {
            const res = await apiFetch("api/auth/register", "POST",form);
            if (res.ok){
                setInfo("Kayıt başarılı, giriş yapın.");

            }else{
                if (res.status === 409) {
                    setError("Kullanıcı adı alınmış.")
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