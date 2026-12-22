import { useState } from 'react'
import {
  ResponseError, type BookingConfirmation, type NewBooking, type BookingConflict,
  type InvalidSlot, type MeetingTypeNotFound, type ValidationError,
} from '../.generated/sdk'
import { bookingsApi } from './api'

type Rejection = ValidationError | BookingConflict | InvalidSlot | MeetingTypeNotFound
  | { code: 'UNKNOWN', message: string }

export function useBooking() {
  const [confirmation, setConfirmation] = useState<BookingConfirmation>()
  const [pending, setPending] = useState(false)

  async function submit(newBooking: NewBooking): Promise<Rejection | undefined> {
    setPending(true)
    try {
      const result = await bookingsApi.createBooking({ idempotencyKey: crypto.randomUUID(), newBooking })
      setConfirmation(result)
    } catch (error) {
      if (error instanceof ResponseError) {
        const body = await error.response.json().catch(() => null)
        if (body?.code) return body
      }
      return { code: 'UNKNOWN', message: 'Не удалось проверить, создана ли запись' }
    } finally {
      setPending(false)
    }
  }

  return { confirmation, pending, submit }
}
