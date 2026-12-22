import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'
import { GuestCalendarApi, ResponseError, type BookingWindow, type MeetingType, type Slot } from '../.generated/sdk'
import App from './App'

const type: MeetingType = {
  id: '07a53ea6-17ce-4d19-8fd0-941ff195a9b2',
  title: 'Знакомство',
  description: 'Вводный звонок',
  durationMinutes: 30,
}
const slot = (day: number, status: Slot['status']): Slot => ({
  start: new Date(2027, 2, day, 10),
  end: new Date(2027, 2, day, 10, 30),
  status,
})
const calendar: BookingWindow = {
  ownerTimeZone: 'Europe/Belgrade',
  windowStart: new Date('2027-03-01T00:00:00+01:00'),
  windowEnd: new Date('2027-03-15T00:00:00+01:00'),
  slots: [slot(2, 'BUSY'), slot(3, 'AVAILABLE'), slot(4, 'AVAILABLE')],
}

beforeEach(() => {
  window.history.replaceState(null, '', '/book/' + type.id)
  vi.spyOn(GuestCalendarApi.prototype, 'getMeetingType').mockResolvedValue(type)
  vi.spyOn(GuestCalendarApi.prototype, 'listSlots').mockResolvedValue(calendar)
})

afterEach(() => {
  cleanup()
  vi.restoreAllMocks()
  window.history.replaceState(null, '', '/')
})

test('по прямой ссылке гость видит ближайшую свободную дату и выбирает время', async () => {
  render(<App />)
  await screen.findByRole('heading', { name: 'Знакомство' })
  screen.getByText('Вводный звонок')
  screen.getByText('30 минут')
  screen.getByText(Intl.DateTimeFormat().resolvedOptions().timeZone)
  screen.getByRole('button', { name: /3 марта 2027/, pressed: true })
  expect(screen.getByRole('button', { name: /^1 марта 2027/ }).hasAttribute('disabled')).toBe(true)
  fireEvent.click(screen.getByRole('button', { name: '10:00–10:30', pressed: false }))
  screen.getByRole('button', { name: '10:00–10:30', pressed: true })
  fireEvent.click(screen.getByRole('button', { name: /^2 марта 2027/ }))
  expect(screen.getByRole('button', { name: /Занято/ }).hasAttribute('disabled')).toBe(true)
  expect(GuestCalendarApi.prototype.listSlots).toHaveBeenCalledTimes(1)
})

test.each([[], [slot(1, 'TOO_SOON'), slot(2, 'BUSY')]].map(slots => ({ slots })))(
  'когда свободного времени нет, гость видит причину и ссылку в каталог ($slots.length)',
  async ({ slots }) => {
    vi.mocked(GuestCalendarApi.prototype.listSlots).mockResolvedValue({ ...calendar, slots })
    render(<App />)
    await screen.findByText('На ближайшие 14 дней свободного времени нет')
    expect(screen.getByRole('link', { name: /В каталог/ }).getAttribute('href')).toBe('/book')
    if (!slots.length) {
      expect(screen.queryByRole('button', { pressed: true })).toBeNull()
    } else {
      screen.getByRole('button', { name: /^1 марта/, pressed: true })
      screen.getByText('Записаться можно минимум за час до начала')
      expect(screen.getByRole('button', { name: /10:00–10:30/ }).hasAttribute('disabled')).toBe(true)
    }
  },
)

test('при обновлении и возврате на вкладку открытая дата сохраняется, пока есть интервалы', async () => {
  const list = vi.mocked(GuestCalendarApi.prototype.listSlots)
  render(<App />)
  fireEvent.click(await screen.findByRole('button', { name: /^4 марта/ }))
  list.mockResolvedValue({ ...calendar, slots: [slot(3, 'AVAILABLE'), slot(4, 'BUSY')] })
  fireEvent.click(screen.getByRole('button', { name: 'Обновить' }))
  await screen.findByText('Занято')
  screen.getByRole('button', { name: /^4 марта/, pressed: true })
  list.mockResolvedValue({ ...calendar, slots: [slot(3, 'AVAILABLE')] })
  fireEvent(document, new Event('visibilitychange'))
  await screen.findByRole('button', { name: /^3 марта/, pressed: true })
  expect(list).toHaveBeenCalledTimes(3)
})

test('сбой запроса можно повторить, а при устаревшей ссылке вернуться в каталог', async () => {
  vi.mocked(GuestCalendarApi.prototype.listSlots)
    .mockRejectedValueOnce(new Error('Network error'))
    .mockRejectedValueOnce(new ResponseError(new Response(null, { status: 404 })))
  render(<App />)
  await screen.findByText('Не удалось загрузить календарь')
  fireEvent.click(screen.getByRole('button', { name: 'Повторить' }))
  await screen.findByText('Тип встречи не найден')
  expect(screen.getByRole('link', { name: /В каталог/ }).getAttribute('href')).toBe('/book')
})
