import { routes } from '@vercel/config/v1'

const backend = process.env.VITE_BACKEND_URL

export const config = {
  rewrites: [
    routes.rewrite('/api/:path*', `${backend}/api/:path*`),
    routes.rewrite('/activity', `${backend}/activity`),
    routes.rewrite('/(.*)', '/index.html'),
  ],
}