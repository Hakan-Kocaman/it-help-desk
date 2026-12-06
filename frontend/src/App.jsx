import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import AccountProvider from "@/context/AccountContext";
import { GuestRoute, ProtectedRoute } from "@/components/RouteGuards";
import { routes } from "@/lib/routes";
import LoginPage from "@/app/(auth)/login/page";
import RegisterPage from "@/app/(auth)/register/page";
import HomePage from "@/app/home/page";
import TicketPage from "@/app/ticket/[ticketNumber]/page";
import WarningPage from "@/app/warning/page";

function App() {
    return (
        <BrowserRouter>
            <AccountProvider>
                <Routes>
                    <Route path={routes.warning} element={<WarningPage />} />

                    <Route element={<GuestRoute />}>
                        <Route path={routes.login} element={<LoginPage />} />
                        <Route path={routes.register} element={<RegisterPage />} />
                    </Route>

                    <Route element={<ProtectedRoute />}>
                        <Route path={routes.home} element={<HomePage />} />
                        <Route path="/ticket/:ticketNumber" element={<TicketPage />} />
                    </Route>

                    <Route path="*" element={<Navigate to={routes.home} replace />} />
                </Routes>
            </AccountProvider>
        </BrowserRouter>
    );
}

export default App;
