import {useEffect, useState} from "react";
import {apiFetch} from "../../../lib/apiFetch.js";

export default function TicketPage(){
    const account = useAccount();
    const error = useState("");
    const info = useState("");
    const loading = useState(false);
    const ticketNumber = useState("");
    useEffect(() => {
        const fetchData = async () => {
            setError("");
            setInfo("");
            setLoading(true);
            try {
                const res = await apiFetch("api/ticket/"+ticketNumber, "GET");
                if (res.ok){
                    const data = await res.data;
                }else{
                    if (res.status === 404) {
                        setError("Talep bulunamadı.")
                    }
                    else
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