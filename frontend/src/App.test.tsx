import { cleanup, render, screen } from '@testing-library/react'
import { afterEach, expect, test } from 'vitest'
import App from './App.tsx'

afterEach(() => {
  cleanup()
  window.history.replaceState(null, '', '/')
})

test('главная предлагает гостю записаться на звонок через каталог типов встреч', () => {
  render(<App />)

  screen.getByRole('heading', { level: 1, name: 'Запишитесь на звонок в удобное время' })
  screen.getByText(/без регистрации/i)
  const booking = screen.getByRole('link', { name: 'Записаться на звонок' })
  expect(booking.getAttribute('href')).toBe('/book')
  expect(document.querySelector('a[href="/admin"]')).toBeNull()
  expect(screen.queryByText('Бэкенд')).toBeNull()
})

test('гость может открыть каталог по прямой ссылке и вернуться на главную', () => {
  window.history.replaceState(null, '', '/book')
  render(<App />)

  screen.getByRole('heading', { level: 1, name: 'Каталог типов встреч' })
  screen.getByText('Скоро здесь можно будет выбрать встречу')
  expect(screen.getByRole('link', { name: 'На главную' }).getAttribute('href')).toBe('/')
})

test('главная объясняет три шага записи по порядку', () => {
  render(<App />)

  screen.getByRole('heading', { name: 'Как это работает' })
  const steps = screen.getAllByRole('listitem')
  expect(steps.map(step => step.textContent)).toEqual([
    expect.stringContaining('Выберите тип встречи'),
    expect.stringContaining('Найдите свободное время'),
    expect.stringContaining('Подтвердите запись'),
  ])
})
