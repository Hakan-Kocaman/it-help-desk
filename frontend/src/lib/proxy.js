import { NextRequest, NextResponse } from "next/server";
import {routes} from "@/lib/routes";

export function proxy(request) {
    const accessToken = request.cookies.get("accessToken")?.value;
    const refreshToken = request.cookies.get("refreshToken")?.value;

    const hasSession = !!accessToken || !!refreshToken;
    const pathname = request.nextUrl.pathname;

    const isAuthPage =
        pathname === routes.login ||
        pathname === routes.register;


    // Token yok ama protected sayfaya gidiyor -> login'e at
    if (!hasSession && !isAuthPage) {
        return NextResponse.redirect(new URL(routes.login, request.url));
    }

    // Token var ama login sayfasına gidiyor -> home'a at
    if (hasSession && isAuthPage) {
        return NextResponse.redirect(new URL(routes.home, request.url));
    }

    return NextResponse.next();
}

export const config = {
    matcher: ["/",
        "/ticket/:path*",
        "/activity",
        "/login",
        "/register",],
};