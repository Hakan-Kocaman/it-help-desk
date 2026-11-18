import { useEffect, useState } from 'react'

function App() {
  const [message, setMessage] = useState('Yükleniyor...')

  useEffect(() => {
    fetch('/api/hello')
      .then((res) => res.json())
      .then((data) => setMessage(data.message))
      .catch(() => setMessage('Backend’e ulaşılamadı. Spring Boot çalışıyor mu?'))
  }, [])

  return (
    <main style={{ padding: '2rem', textAlign: 'center' }}>
      <h1>React + Spring Boot</h1>
      <p>{message}</p>
    </main>
  )
}

export default App
