import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, expect, test, vi } from 'vitest'
import { MeetingTypesApi, ResponseError } from '../.generated/sdk'
import App from './App.tsx'

const intro = {
  title: 'Знакомство',
  description: 'Вводный звонок',
  durationMinutes: 45,
} as const
const id = '07a53ea6-17ce-4d19-8fd0-941ff195a9b2'

afterEach(() => {
  cleanup()
  vi.restoreAllMocks()
  vi.unstubAllGlobals()
  window.history.replaceState(null, '', '/')
})

async function openTypes() {
  vi.spyOn(MeetingTypesApi.prototype, 'listMeetingTypes').mockResolvedValue([])
  window.history.replaceState(null, '', '/admin')
  render(<App />)
  screen.getByRole('tab', { name: 'Встречи', selected: true })
  fireEvent.click(screen.getByRole('tab', { name: 'Типы встреч' }))
  await screen.findByText('Типов встреч пока нет')
}

function fillForm(title: string, description: string) {
  fireEvent.change(screen.getByLabelText('Название'), { target: { value: title } })
  fireEvent.change(screen.getByLabelText('Описание'), { target: { value: description } })
  fireEvent.click(screen.getByRole('radio', { name: '45 минут' }))
  fireEvent.click(screen.getByRole('button', { name: 'Создать тип встречи' }))
}

test('владелец создаёт тип встречи через SDK и копирует прямую ссылку', async () => {
  const create = vi.spyOn(MeetingTypesApi.prototype, 'createMeetingType').mockResolvedValue({ id, ...intro })
  const writeText = vi.fn().mockResolvedValue(undefined)
  vi.stubGlobal('navigator', { clipboard: { writeText } })
  await openTypes()

  fillForm(' Знакомство ', ' Вводный звонок ')
  await screen.findByRole('heading', { name: 'Знакомство' })
  expect(create).toHaveBeenCalledWith({ newMeetingType: intro })
  screen.getByRole('tab', { name: 'Типы встреч', selected: true })
  fireEvent.click(screen.getByRole('button', { name: 'Скопировать ссылку' }))
  await screen.findByText('Ссылка скопирована')
  expect(writeText).toHaveBeenCalledWith(window.location.origin + '/book/' + id)
})

test('форма сохраняет ввод и показывает ошибки у полей при проверке и дубликате', async () => {
  const duplicate = {
    code: 'MEETING_TYPE_ALREADY_EXISTS',
    fields: { title: 'Тип встречи с таким названием и длительностью уже есть.' },
  }
  const create = vi.spyOn(MeetingTypesApi.prototype, 'createMeetingType')
    .mockRejectedValue(new ResponseError(Response.json(duplicate, { status: 409 })))
  await openTypes()

  fillForm('  ', 'я'.repeat(501))
  screen.getByText('Введите название от 1 до 100 символов.')
  screen.getByText('Введите описание от 1 до 500 символов.')
  expect(create).not.toHaveBeenCalled()
  fillForm(' Знакомство ', 'Другой звонок')
  await screen.findByText(duplicate.fields.title)
  expect((screen.getByLabelText('Название') as HTMLInputElement).value).toBe(' Знакомство ')
  screen.getByDisplayValue('Другой звонок')
  screen.getByRole('radio', { name: '45 минут', checked: true })
})
