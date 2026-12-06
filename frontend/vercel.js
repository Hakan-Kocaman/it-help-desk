const backend = process.env.VITE_BACKEND_URL

export const config = {
  rewrites: [
    { source: '/api/:path*', destination: `${backend}/api/:path*` },
    { source: '/activity', destination: `${backend}/activity` },
    { source: '/(.*)', destination: '/index.html' },
  ],
}