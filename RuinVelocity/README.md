# RuinVelocity 1.1.3

Velocity proxy plugin for RuinWorld / RuinStudio. Owner: **Vlad_mine**.

## Сборка
Откройте вкладку **Actions** репозитория и запустите workflow **Build RuinVelocity** либо отправьте изменение в папку `RuinVelocity/`. Требуется Java 21 и Maven. Готовый JAR появится в артефактах workflow.

## Команды и права
- `/blacklist add <игрок>`, `/blacklist remove <игрок>`, `/blacklist list` — `ruinvelocity.blacklist`
- `/find <игрок>` — `ruinvelocity.find`
- `/hub` — `ruinvelocity.hub`

Настройки находятся в `plugins/ruinvelocity/config.yml`. Имена лобби должны совпадать с настройками Velocity. Старый `blacklist.txt` импортируется в SQLite без удаления исходного файла.
