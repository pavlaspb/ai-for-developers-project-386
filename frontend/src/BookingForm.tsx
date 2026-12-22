import { useEffect, useRef, useState, type SubmitEvent } from 'react'
import type { BookingConfirmation, MeetingType, Slot, ValidationError } from '../.generated/sdk'
import type { useBooking } from './useBooking'

const date = new Intl.DateTimeFormat('ru', { day: 'numeric', month: 'long', year: 'numeric' })
const time = new Intl.DateTimeFormat('ru', { hour: '2-digit', minute: '2-digit' })

type Summary = Pick<BookingConfirmation, 'title' | 'start' | 'end'>

export function BookingSummary({ title, start, end }: Summary) {
  const summary = useRef<HTMLDivElement>(null)
  const timestamp = start.getTime()
  useEffect(() => {
    summary.current?.focus()
    summary.current?.scrollIntoView?.({ block: 'start' })
  }, [timestamp])

  return (
    <div className="booking-summary" tabIndex={-1} ref={summary}>
      <h2>{title}</h2>
      <p>{date.format(start)}</p>
      <strong>{time.format(start)}–{time.format(end)}</strong>
      <p>{time.resolvedOptions().timeZone}</p>
    </div>
  )
}

type Props = { type: MeetingType, slot: Slot, booking: ReturnType<typeof useBooking> }

export default function BookingForm({ type, slot, booking }: Props) {
  const [errors, setErrors] = useState<ValidationError['fields']>({})

  async function submit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    if (booking.pending) return
    const values = new FormData(event.currentTarget)
    const guestName = String(values.get('guestName')).trim()
    const guestEmail = String(values.get('guestEmail')).trim()
    const comment = String(values.get('comment')).trim()
    const fields: ValidationError['fields'] = {}
    if (!guestName || [...guestName].length > 100) fields.guestName = 'Введите имя от 1 до 100 символов.'
    if ([...guestEmail].length > 254 || !/^[^@\s]+@[^@\s.]+(?:\.[^@\s.]+)+$/.test(guestEmail)) {
      fields.guestEmail = 'Введите email до 254 символов, например fox@example.org.'
    }
    if ([...comment].length > 500) fields.comment = 'Сократите комментарий до 500 символов.'
    setErrors(fields)
    if (Object.keys(fields).length) return
    const rejection = await booking.submit({
      meetingTypeId: type.id, start: slot.start, guestName, guestEmail, comment: comment || undefined,
    })
    if (rejection?.code === 'VALIDATION_ERROR') {
      const { guestName, guestEmail, comment, ...other } = rejection.fields
      setErrors({ guestName, guestEmail, comment, body: Object.values(other).join(' ') })
    } else if (rejection) {
      setErrors({ body: rejection.message })
    }
  }

  return (
    <form className="guest-layout" aria-label="Запись на звонок" noValidate onSubmit={submit}>
      <div>
        <BookingSummary title={type.title} {...slot} />
        <p>
          Это учебный календарь. Любой, кто откроет страницу владельца, сможет увидеть данные записи.
          Используйте вымышленные имя и адрес электронной почты. Не указывайте личные данные в комментарии.
        </p>
      </div>
      <div className="booking-fields">
        <h2>Ваши данные</h2>
        <label htmlFor="guestName">Имя или псевдоним</label>
        <input id="guestName" name="guestName" required disabled={booking.pending}
          aria-invalid={!!errors.guestName} aria-describedby={errors.guestName ? 'guestName-error' : undefined} />
        {errors.guestName && <p role="alert" id="guestName-error">{errors.guestName}</p>}
        <label htmlFor="guestEmail">Email</label>
        <input type="email" id="guestEmail" name="guestEmail" required disabled={booking.pending}
          aria-invalid={!!errors.guestEmail} aria-describedby={errors.guestEmail ? 'guestEmail-error' : undefined} />
        {errors.guestEmail && <p role="alert" id="guestEmail-error">{errors.guestEmail}</p>}
        <label htmlFor="comment">Комментарий (необязательно)</label>
        <textarea id="comment" name="comment" rows={3} disabled={booking.pending}
          aria-invalid={!!errors.comment} aria-describedby={errors.comment ? 'comment-error' : undefined} />
        {errors.comment && <p role="alert" id="comment-error">{errors.comment}</p>}
        {errors.body && <p role="alert">{errors.body}</p>}
        <button className="action" disabled={booking.pending}>
          {booking.pending ? 'Подтверждаем…' : 'Подтвердить запись'}
        </button>
      </div>
    </form>
  )
}
