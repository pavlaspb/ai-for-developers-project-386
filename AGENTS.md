# Календарь звонков

- В `backend/` находится Spring Boot с Maven Wrapper, в `frontend/` — React, TypeScript и Vite.
- После клонирования изучи `mise.toml`, выполни `mise trust` и `mise install`. Команды ниже запускай из корня.
- Для разработки открой два терминала. В первом выполни `mise run dev:backend`, во втором — `mise run dev:frontend`. Открой адрес, который напечатает Vite.
- `mise run lint` проверяет код, `mise run test` запускает JUnit и Vitest. Перед отправкой изменений выполни `mise run check`. Эту же команду запускает CI.
- Используй Conventional Commits (`тип(область): описание`). Область необязательна. Пример — `test(backend): check health endpoint`.
- В конце заголовка каждого коммита реализации указывай номер соответствующего тикета GitHub в скобках. Пример — `feat(booking): запись на свободный слот (#12)`.
- Сохраняй файл Хекслета `.github/workflows/hexlet-check.yml` без изменений.

## Agent skills

Скиллы проекта находятся в `.agents/skills/`. В Codex явно указывай нужный скилл через `$`, например `$wayfinder`, `$to-spec`, `$to-tickets` или `$implement-spec`.

### Issue tracker

Карту решений, спецификации и задачи веди в GitHub Issues проекта `pavlaspb/ai-for-developers-project-386`. Перед работой с ними прочитай [правила трекера](docs/agents/issue-tracker.md).

### Triage labels

При разборе входящих задач используй [пять стандартных меток](docs/agents/triage-labels.md).

### Domain docs

У календаря общий словарь `GLOSSARY.md` и каталог решений `docs/adr/`. Перед изучением кода прочитай [правила работы с документами](docs/agents/domain.md).
