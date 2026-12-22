import { useEffect, useState } from 'react'
import type { MeetingType } from '../.generated/sdk'
import { meetingTypesApi } from './api'

export default function MeetingTypeCatalog() {
  const [types, setTypes] = useState<MeetingType[] | 'loading' | 'error'>('loading')

  useEffect(() => {
    if (types !== 'loading') return
    const controller = new AbortController()
    const { signal } = controller
    meetingTypesApi.listMeetingTypes({ signal }).then(
      result => { if (!signal.aborted) setTypes(result) },
      () => { if (!signal.aborted) setTypes('error') },
    )
    return () => controller.abort()
  }, [types])

  return (
    <main className="catalog">
      <title>Каталог типов встреч — Календарь звонков</title>
      <img src="/favicon.svg" width="64" height="64" alt="" />
      <h1>Каталог типов встреч</h1>
      {types === 'loading' && <p role="status">Загружаем каталог…</p>}
      {types === 'error' && (
        <div role="alert">
          <p>Не удалось загрузить каталог</p>
          <button className="action" type="button" onClick={() => setTypes('loading')}>Повторить</button>
        </div>
      )}
      {Array.isArray(types) && types.length === 0 && <p role="status">Пока нет доступных типов встреч</p>}
      {Array.isArray(types) && types.length > 0 && (
        <ul className="meeting-types">
          {types.map(type => (
            <li key={type.id}>
              <h2>{type.title}</h2>
              <span className="duration">
                <svg aria-hidden="true" viewBox="0 0 24 24" width="18" height="18">
                  <circle cx="12" cy="12" r="9.5" />
                  <path d="M12 6.5V12l4 2.5" />
                </svg>
                {type.durationMinutes} минут
              </span>
              <p>{type.description}</p>
              <a className="pick-time" href={`/book/${type.id}`}>
                Выбрать время <span aria-hidden="true">→</span>
              </a>
            </li>
          ))}
        </ul>
      )}
      <a className="back" href="/">На главную</a>
    </main>
  )
}
