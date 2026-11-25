import {useEffect, useState} from "react";
import {apiFetch} from "../../lib/apiFetch.js";

export default function HomePage(){
    const account = useAccount();
    const error = useState("");
    const info = useState("");
    const loading = useState(false);

    useEffect(() => {
        const fetchData = async () => {
            setError("");
            setInfo("");
            setLoading(true);
            try {
                const res = await apiFetch("api/home", "GET");
                if (res.ok){
                    const data = await res.data;
                }else{
                    setError("Beklenmeyen bir hata oluştu.")
                }

            }catch {
                setError("Beklenmeyen bir hata oluştu.")
            }
            finally {
                setLoading(false);

            }
        }
        fetchData();
    },[]);
}