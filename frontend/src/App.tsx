import { useEffect, useState } from 'react'
import './App.css'

type Check = { status: string; time: string; healthy: boolean }

async function checkHealth(signal: AbortSignal): Promise<Check> {
  const response = await fetch('/actuator/health', { cache: 'no-store', signal })
  const data = await response.json()
  if (typeof data?.status !== 'string' || !data.status) {
    throw new Error('Некорректный ответ сервера')
  }

  return {
    status: data.status,
    healthy: response.ok && data.status === 'UP',
    time: new Date().toLocaleTimeString('ru-RU'),
  }
}

export default function App() {
  const [attempt, setAttempt] = useState(0)
  const [check, setCheck] = useState<Check | null>(null)
  const [failed, setFailed] = useState(false)
  const pending = !check && !failed

  useEffect(() => {
    const controller = new AbortController()
    const signal = AbortSignal.any([controller.signal, AbortSignal.timeout(5000)])
    checkHealth(signal)
      .then(result => {
        if (!controller.signal.aborted) setCheck(result)
      })
      .catch(() => {
        if (!controller.signal.aborted) setFailed(true)
      })
    return () => controller.abort()
  }, [attempt])

  function refresh() {
    setCheck(null)
    setFailed(false)
    setAttempt(value => value + 1)
  }

  return (
    <main>
      <header>
        <img src="/favicon.svg" width="44" height="44" alt="" />
        <h1>Календарь звонков</h1>
      </header>
      <section aria-label="Состояние сервера">
        <div className="row" role="status">
          <div>
            <h2>Бэкенд</h2>
            <p>Spring Boot</p>
          </div>
          <strong className={pending ? 'pending' : check?.healthy ? 'healthy' : 'error'}>
            {check?.status ?? (failed ? 'Нет связи' : 'Проверка…')}
          </strong>
        </div>
        <footer className="row">
          <p>{check ? 'Проверено в ' + check.time : failed ? 'Нет ответа от сервера' : 'Запрос к серверу…'}</p>
          <button type="button" disabled={pending} onClick={refresh}>
            <svg aria-hidden="true" width="16" height="16" viewBox="0 0 24 24" fill="none"
              stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M21 12a9 9 0 1 1-2.64-6.36L21 8m0-6v6h-6" />
            </svg>
            Обновить
          </button>
        </footer>
      </section>
    </main>
  )
}
