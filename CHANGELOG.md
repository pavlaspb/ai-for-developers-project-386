# Changelog

## 1.0.0 (2026-12-22)


### Features

* **booking:** подтвердить запись и исключить пересечения звонков ([#15](https://github.com/pavlaspb/ai-for-developers-project-386/issues/15)) ([57de758](https://github.com/pavlaspb/ai-for-developers-project-386/commit/57de75851dcf56879019864b4f9863d9c2bb8e31))
* **booking:** подтверждение записи гостя через форму календаря ([#15](https://github.com/pavlaspb/ai-for-developers-project-386/issues/15)) ([02966b6](https://github.com/pavlaspb/ai-for-developers-project-386/commit/02966b67c94611436626ff0b3d6a649989fe25df))
* **booking:** расписание владельца с деталями и автоматической сменой текущего звонка ([#18](https://github.com/pavlaspb/ai-for-developers-project-386/issues/18)) ([e6a5043](https://github.com/pavlaspb/ai-for-developers-project-386/commit/e6a5043482cedbf84a1a12636735e3aa984a3965))
* **booking:** список незавершённых встреч всех типов для владельца ([#18](https://github.com/pavlaspb/ai-for-developers-project-386/issues/18)) ([cb645cf](https://github.com/pavlaspb/ai-for-developers-project-386/commit/cb645cfcd7e5a8d0b9924887295286fa5e6f9931))
* **calendar:** показать свободное время в часовом поясе гостя ([#14](https://github.com/pavlaspb/ai-for-developers-project-386/issues/14)) ([7230344](https://github.com/pavlaspb/ai-for-developers-project-386/commit/723034434d560afd2c6b043c581fec45eca0d563))
* **calendar:** реализовать запись на звонок и расписание владельца ([#10](https://github.com/pavlaspb/ai-for-developers-project-386/issues/10)) ([c8dbdfb](https://github.com/pavlaspb/ai-for-developers-project-386/commit/c8dbdfb9c6b5b2d9b71b3feab34ffc22ddd3c274))
* **catalog:** показать типы встреч через TypeSpec, Spring и SDK ([#11](https://github.com/pavlaspb/ai-for-developers-project-386/issues/11)) ([3ee78f4](https://github.com/pavlaspb/ai-for-developers-project-386/commit/3ee78f4a60b20f2fa0f7ea3aec584866635afce4))
* **deploy:** запустить календарь на Render Free ([#22](https://github.com/pavlaspb/ai-for-developers-project-386/issues/22)) ([fd274bd](https://github.com/pavlaspb/ai-for-developers-project-386/commit/fd274bd7616a0db11e5ae279a44c79694664632f))
* **deploy:** настроить порт календаря и подключение Render MCP ([#22](https://github.com/pavlaspb/ai-for-developers-project-386/issues/22)) ([1723126](https://github.com/pavlaspb/ai-for-developers-project-386/commit/1723126bbd879f510de5628969d3ff5b006953cf))
* **docker:** собрать календарь и проверить запись двух гостей в контейнере ([#19](https://github.com/pavlaspb/ai-for-developers-project-386/issues/19)) ([95c5099](https://github.com/pavlaspb/ai-for-developers-project-386/commit/95c5099cb9bef85db783f926fd00c59f182f4307))
* **frontend:** add guest homepage and meeting type catalog placeholder ([59dbe4b](https://github.com/pavlaspb/ai-for-developers-project-386/commit/59dbe4ba7b0ae3c0b6e485708ff469662b62d79c))
* **meeting-types:** создавать типы встреч и копировать ссылки владельца ([#13](https://github.com/pavlaspb/ai-for-developers-project-386/issues/13)) ([1252459](https://github.com/pavlaspb/ai-for-developers-project-386/commit/125245909a24c1c59a8c155276e2cac41fe69d70))


### Bug Fixes

* **booking:** проверять формат email и UUID при подтверждении записи ([#15](https://github.com/pavlaspb/ai-for-developers-project-386/issues/15)) ([32aac16](https://github.com/pavlaspb/ai-for-developers-project-386/commit/32aac160be309049a17db8d7adfb2ac286eeb27e))
* **booking:** сохранять ключ при неизвестном исходе попытки ([#17](https://github.com/pavlaspb/ai-for-developers-project-386/issues/17)) ([de2a571](https://github.com/pavlaspb/ai-for-developers-project-386/commit/de2a571fda017647c2fb091814704504671a9138))
* **booking:** сохранять форму при конфликте и повторном выборе времени ([#16](https://github.com/pavlaspb/ai-for-developers-project-386/issues/16)) ([a1cc0b2](https://github.com/pavlaspb/ai-for-developers-project-386/commit/a1cc0b25c7fb88e9b7e7b1211ca5d943e47e5735))
* **calendar:** сохранять слоты после перевода часов в полночь ([#14](https://github.com/pavlaspb/ai-for-developers-project-386/issues/14)) ([49f53c4](https://github.com/pavlaspb/ai-for-developers-project-386/commit/49f53c44be3acd4e580a8999d13d96449f7b5b0b))
