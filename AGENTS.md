# Календарь звонков

- В `backend/` находится Spring Boot с Maven Wrapper, в `frontend/` — React, TypeScript и Vite.
- После клонирования изучи `mise.toml`, выполни `mise trust` и `mise install`. Команды ниже запускай из корня.
- Для разработки открой два терминала. В первом выполни `mise run dev:backend`, во втором — `mise run dev:frontend`. Открой адрес, который напечатает Vite.
- `mise run lint` проверяет код, `mise run test` запускает JUnit. Перед отправкой изменений выполни `mise run check`. Эту же команду запускает CI.
- Используй Conventional Commits (`тип(область): описание`). Область необязательна. Пример — `test(backend): check health endpoint`.
- Сохраняй файл Хекслета `.github/workflows/hexlet-check.yml` без изменений.
