# Лабораторная работа №7

## Цель

Конфигурация музыкального сервиса вынесена из Java-кода во внешние файлы. Один и тот же JAR можно
запускать с окружениями `dev` и `test`, не выполняя повторную сборку.

## Конфигурации

| Параметр | dev | test |
| --- | ---: | ---: |
| `playlist.max.tracks` | 2 | 4 |
| `demo.max.duration.minutes` | 3 | 10 |

Для одинакового демонстрационного сценария:

- `dev` отклоняет третий трек и демо-прослушивание длительностью 5 минут;
- `test` разрешает третий трек и демо-прослушивание длительностью 5 минут.

## Выбор файла

Основной способ — системное свойство Java:

```powershell
-Dapp.config=config/dev.properties
```

Дополнительно поддерживается переменная окружения `APP_CONFIG`. Приоритет выбора:

1. `-Dapp.config=...`;
2. `APP_CONFIG`;
3. `config/dev.properties` по умолчанию.

## Локальная проверка

```powershell
Set-Location -LiteralPath "C:\General\IPPRPO-Lab4"

$java = "C:\Users\vugor\.jdks\temurin-21.0.12.1\bin\java.exe"
$jar = "target\music-service-1.0-SNAPSHOT.jar"
$env:ACCOUNT_SETTINGS_TOKEN = Read-Host "Enter a fictitious local token"

mvn clean package

& $java "-Dapp.config=config/dev.properties" -cp $jar music.config.ConfigurationCheck
& $java "-Dapp.config=config/test.properties" -cp $jar music.config.ConfigurationCheck
```

Запуск основного приложения:

```powershell
& $java "-Dapp.config=config/dev.properties" -jar $jar
```

Основное приложение не требует секрет для обычного запуска. Секрет используется отдельной операцией проверки
настроек аккаунта в `ConfigurationCheck`.

## Проверка одного JAR

```powershell
Get-FileHash -LiteralPath $jar -Algorithm SHA256
```

Выполнить команду до и после запусков с `dev` и `test`. Хэш должен остаться одинаковым.

## Jenkins Credentials

Перед отправкой Jenkinsfile необходимо создать Credential:

1. `Manage Jenkins` → `Credentials`.
2. `System` → `Global credentials` → `Add Credentials`.
3. Kind: `Secret text`.
4. Secret: любое фиктивное учебное значение.
5. ID: `music-account-settings-token`.
6. Description: `Lab 7 music account settings token`.

Само значение не добавляется в Git и не выводится приложением. Jenkins передаёт его только внутри этапа
`Configuration Check` через переменную `ACCOUNT_SETTINGS_TOKEN`.

После создания Credential открыть `Build with Parameters`, выбрать `dev` или `test` и запустить Pipeline.

## Негативные сценарии

Приложение завершает проверку с ошибкой, если:

- отсутствует обязательный параметр;
- числовой параметр содержит текст;
- лимит равен нулю или отрицательный;
- окружение отличается от `dev` и `test`;
- файл конфигурации не найден;
- Jenkins не передал обязательный тестовый Credential.

Ошибочные значения не заменяются случайными значениями по умолчанию.
