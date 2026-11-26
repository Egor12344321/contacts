# Контакты

Телефонная книга на Java 17, Spring Boot, Spring MVC и Spring Data MongoDB.
Браузерный интерфейс раздаёт сам Spring Boot. Исходники и конфигурация Docker
находятся в одном проекте.

## Запуск в PowerShell

Распакуйте папку `contacts` на диск D. Итоговый путь к файлу сборки —
`D:\contacts\pom.xml`. Понадобятся JDK 17 и Docker Desktop с Docker Compose.
Maven Wrapper сам загрузит Maven при первом запуске.

```powershell
Set-Location D:\contacts
java -version
javac -version
.\mvnw.cmd -version
docker compose up -d
docker compose ps
.\mvnw.cmd spring-boot:run
```

Если `java -version` показывает Java 8, временно настройте текущий терминал.
Подставьте реальный путь к установленной JDK 17.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
.\mvnw.cmd -version
```

Приложение — http://127.0.0.1:8080/. Проверка приложения и MongoDB —
http://127.0.0.1:8080/actuator/health. Список в JSON —
http://127.0.0.1:8080/api/contacts.

## Проверка и скриншоты

1. В терминале из `D:\contacts` покажите вывод Maven Wrapper с Java 17,
   состояние контейнера MongoDB и запуск Spring Boot.
2. Откройте `/api/contacts` до добавления записей. При пустой локальной базе
   ответ равен `[]`.
3. Откройте главную страницу, нажмите «Новый контакт» и заполните форму.
   Используйте имя «Алексей», почту `alexey@example.com` и телефон
   `+7 900 555-01-25`. Сделайте кадр заполненной формы и кадр записи в списке.
4. Измените имя на «Алексей Смирнов», сохраните и снимите обновлённый список.
5. Удалите запись и снимите результат. Если база была пуста до проверки,
   снова появится сообщение «Список контактов пуст».

| Метод | Маршрут | Успешный статус |
|---|---|---|
| GET | /api/contacts | 200 |
| GET | /api/contacts/{id} | 200 |
| POST | /api/contacts | 201 |
| PUT | /api/contacts/{id} | 200 |
| DELETE | /api/contacts/{id} | 204 |

## Развёртывание на Render

В корне проекта предусмотрены `Dockerfile` и `render.yaml`. Render собирает
образ из исходников Git-репозитория. Сервис принимает порт из переменной
`PORT`, а `/actuator/health` проверяет доступность MongoDB. Для Atlas
используется отдельный пользователь с ролью `readWrite` для базы
`contacts`. В Atlas разрешите исходящие IP сервиса Render. В Render
добавьте строку подключения с учётными данными как секрет `MONGODB_URI`.
Имя базы по умолчанию — `contacts`.

Для отчёта после запуска нужны скриншоты кластера Atlas, настроек сервиса
со скрытым значением секрета, журнала успешного развёртывания, приложения
по адресу Render и добавленной тестовой записи в коллекции
`contacts.contacts`.
