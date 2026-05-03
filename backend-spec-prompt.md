# Промпт: Реализация Ktor-бэкенда для приложения Cats Cafe

## Задача

Реализуй REST API бэкенд на **Ktor** для мобильного приложения «Cats Cafe» (Android). Ниже описаны все необходимые эндпоинты, модели запросов/ответов, правила аутентификации и бизнес-логика.

---

## Технологический стек

- **Ktor** (последняя стабильная версия) — HTTP-сервер
- **kotlinx.serialization** — сериализация JSON
- **Exposed** — работа с БД (или любой другой ORM/SQL-клиент на Kotlin)
- **MySQL 8+** (или H2 для dev/тестов) — база данных
- **JWT** — аутентификация (библиотека `ktor-server-auth-jwt`)
- **BCrypt** — хэширование паролей
- Все ответы — `Content-Type: application/json`
- Базовый путь всех эндпоинтов: `/` (без префикса `/api/v1`, если не указано иное)

---

## Аутентификация

### Механизм
- После успешного логина/регистрации сервер возвращает **JWT access-token**.
- Все защищённые эндпоинты требуют заголовка: `Authorization: Bearer <token>`.
- Эндпоинты `POST /auth/login` и `POST /auth/register` — **публичные** (без токена).

### JWT-payload (claims)
```json
{
  "sub": "<userId>",
  "email": "<email>"
}
```

---

## Модели данных (таблицы / entities)

### User
| Поле | Тип | Описание |
|------|-----|---------|
| id | UUID | PK |
| name | String | Имя пользователя |
| email | String | Уникальный |
| passwordHash | String | BCrypt |
| createdAt | Timestamp | |

### Cat
| Поле | Тип | Описание |
|------|-----|---------|
| id | UUID | PK |
| name | String | |
| description | String | Темперамент / краткое описание |
| ageLabel | String | Человекочитаемый возраст, напр. «3 года» |
| imageUrl | String? | URL картинки |
| isNew | Boolean | Новый житель кафе |
| isLookingForHome | Boolean | Ищет дом |
| age | String | Возраст для детальной страницы |
| breed | String | Порода |
| temperament | String | Темперамент (подробно) |
| bio | String | Биография |

### Booking
| Поле | Тип | Описание |
|------|-----|---------|
| id | UUID | PK |
| userId | UUID | FK → User |
| bookingTime | Timestamp | Дата и время брони в UTC |
| guestsCount | Int | Количество гостей |
| status | Enum | `upcoming` / `past` / `cancelled` |
| qrCodeUrl | String? | URL QR-кода (генерируется при создании) |
| createdAt | Timestamp | |

### NewsItem
| Поле | Тип | Описание |
|------|-----|---------|
| id | UUID | PK |
| title | String | |
| description | String | |
| imageUrl | String? | |
| publishedAt | String | Человекочитаемая дата, напр. «1 декабря 2025 г.» |

### Donation
| Поле | Тип | Описание |
|------|-----|---------|
| id | UUID | PK |
| userId | UUID | FK → User |
| catId | UUID | FK → Cat |
| amount | Int | Сумма в рублях |
| date | String | Человекочитаемая дата |
| createdAt | Timestamp | |

---

## Эндпоинты

---

### 1. Аутентификация

#### `POST /auth/register`
Регистрация нового пользователя.

**Публичный** (без токена).

**Request body:**
```json
{
  "name": "Иван Иванов",
  "email": "ivan@example.com",
  "password": "secret123"
}
```

**Response `200 OK`:**
```json
{
  "access_token": "<jwt>",
  "token_type": "Bearer"
}
```

**Ошибки:**
- `409 Conflict` — пользователь с таким email уже существует.
- `400 Bad Request` — невалидные поля (пустые имя/email/пароль, некорректный формат email).

---

#### `POST /auth/login`
Вход в аккаунт.

**Публичный** (без токена).

**Request body:**
```json
{
  "email": "ivan@example.com",
  "password": "secret123"
}
```

**Response `200 OK`:**
```json
{
  "access_token": "<jwt>",
  "token_type": "Bearer"
}
```

**Ошибки:**
- `401 Unauthorized` — неверный email или пароль.
- `400 Bad Request` — пустые поля.

---

### 2. Каталог котов

#### `GET /cats`
Список всех котов в кафе.

**Защищённый** (требует токен).

**Response `200 OK`:**
```json
[
  {
    "id": "uuid",
    "name": "Мурзик",
    "description": "Спокойный, ласковый",
    "age_label": "3 года",
    "image_url": "https://...",
    "is_new": false,
    "is_looking_for_home": true
  }
]
```

---

#### `GET /cats/{id}`
Детальная информация о конкретном коте.

**Защищённый** (требует токен).

**Path param:** `id` — UUID кота.

**Response `200 OK`:**
```json
{
  "id": "uuid",
  "name": "Мурзик",
  "image_url": "https://...",
  "is_looking_for_home": true,
  "age": "3 года",
  "breed": "Британская короткошёрстная",
  "temperament": "Спокойный, ласковый",
  "bio": "Мурзик — настоящий джентльмен..."
}
```

**Ошибки:**
- `404 Not Found` — кот с таким id не найден.

---

### 3. Новости

#### `GET /news`
Лента новостей кафе.

**Защищённый** (требует токен).

**Response `200 OK`:**
```json
[
  {
    "id": "uuid",
    "title": "Скидка 20% на все напитки!",
    "description": "С понедельника по пятницу...",
    "image_url": "https://...",
    "published_at": "1 декабря 2025 г."
  }
]
```

Новости возвращаются в порядке убывания даты публикации (новые первыми).

---

### 4. Бронирование

#### `GET /slots?date={date}`
Список временных слотов для выбранной даты.

**Защищённый** (требует токен).

**Query param:** `date` — дата в формате `YYYY-MM-DD`.

**Бизнес-логика:**
- Рабочие слоты: 10:00, 11:00, 12:00, 13:00, 14:00, 15:00, 16:00, 17:00, 18:00, 19:00.
- Слот `is_available = false`, если в таблице `bookings` уже есть запись с `booking_time` на данную дату и время, со статусом `upcoming`.

**Response `200 OK`:**
```json
[
  { "time": "10:00", "is_available": true },
  { "time": "11:00", "is_available": true },
  { "time": "12:00", "is_available": false },
  ...
]
```

---

#### `POST /bookings`
Создание нового бронирования.

**Защищённый** (требует токен). Бронирование создаётся для аутентифицированного пользователя.

**Request body:**
```json
{
  "booking_time": "2026-05-15T14:00:00",
  "guests_count": 2
}
```

`booking_time` — ISO 8601 без временной зоны (`LocalDateTime`). Клиент формирует из выбранной даты (`YYYY-MM-DD`) и времени (`HH:mm`).

**Response `200 OK`** (пустое тело или `{}`).

**Бизнес-логика:**
- Создать запись в таблице `Booking` со статусом `upcoming`.
- Если слот уже занят — `409 Conflict`.

**Ошибки:**
- `409 Conflict` — выбранный слот уже недоступен.
- `400 Bad Request` — невалидные поля.

---

#### `GET /bookings/nearest`
Ближайшее предстоящее бронирование текущего пользователя.

**Защищённый** (требует токен).

**Бизнес-логика:**
- Из таблицы `bookings` взять запись с `userId` из JWT, статус `upcoming`, `booking_time >= NOW()`, отсортировать по `booking_time ASC`, взять первую.
- Если нет — `404 Not Found`.

**Response `200 OK`:**
```json
{
  "booking_time": "2026-05-15T14:00:00",
  "guests_count": 2,
  "qr_code_url": null
}
```

**Ошибки:**
- `404 Not Found` — нет предстоящих бронирований.

---

#### `GET /bookings/my`
Список всех бронирований текущего пользователя.

**Защищённый** (требует токен).

**Бизнес-логика:**
- Вернуть все бронирования пользователя из JWT.
- Статус `upcoming` автоматически считать `past`, если `booking_time < NOW()` (при чтении или через scheduled job).
- Сортировка: сначала `upcoming`, затем `past`, затем `cancelled`.

**Response `200 OK`:**
```json
[
  {
    "id": "uuid",
    "booking_time": "2026-05-15T14:00:00",
    "guests_count": 2,
    "status": "upcoming"
  },
  {
    "id": "uuid",
    "booking_time": "2026-04-10T16:30:00",
    "guests_count": 3,
    "status": "past"
  }
]
```

Возможные значения поля `status`: `upcoming`, `past`, `cancelled`.

---

### 5. Пожертвования

#### `GET /donations`
Список пожертвований текущего пользователя.

**Защищённый** (требует токен).

**Response `200 OK`:**
```json
[
  {
    "id": "uuid",
    "cat_name": "Мурзик",
    "amount": 150,
    "date": "28 апреля 2026"
  }
]
```

Записи возвращаются в порядке убывания даты (новые первыми).

---

## Формат ошибок

Все ошибки возвращаются в едином формате:
```json
{
  "error": "Описание ошибки на русском языке"
}
```

---

## Общие требования

### Структура проекта (Ktor)
```
src/
  main/
    kotlin/
      Application.kt          — точка входа, configurePlugins()
      plugins/
        Routing.kt            — регистрация всех роутеров
        Serialization.kt      — настройка kotlinx.serialization
        Authentication.kt     — JWT-конфигурация
        Databases.kt          — настройка Exposed / коннект к БД
      features/
        auth/
          AuthRoutes.kt
          AuthService.kt
          AuthModels.kt
        cats/
          CatsRoutes.kt
          CatsService.kt
          CatsModels.kt
        news/
          NewsRoutes.kt
          NewsService.kt
          NewsModels.kt
        bookings/
          BookingsRoutes.kt
          BookingsService.kt
          BookingsModels.kt
        donations/
          DonationsRoutes.kt
          DonationsService.kt
          DonationsModels.kt
      db/
        DatabaseFactory.kt
        tables/               — Exposed Table-объекты
```

### Конфигурация (`application.conf` / `application.yaml`)
```hocon
ktor {
  deployment {
    port = 8080
  }
  application {
    modules = [ ru.kvartalovea.catscafe.ApplicationKt.module ]
  }
}

jwt {
  secret = "change-me-in-production"
  issuer = "cats-cafe-backend"
  audience = "cats-cafe-android"
  realm = "Cats Cafe"
  expiresInMs = 86400000  # 24 часа
}

database {
  url = "jdbc:mysql://localhost:3306/catscafe?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
  user = "root"
  password = "root"
  driver = "com.mysql.cj.jdbc.Driver"
}
```

### Инициализация данных (seed)
При первом запуске, если таблица `cats` пуста, заполни её следующими котами:

| id | name | description | ageLabel | breed | temperament | isNew | isLookingForHome |
|----|------|-------------|----------|-------|-------------|-------|-----------------|
| (uuid) | Мурзик | Спокойный, ласковый | 3 года | Британская короткошёрстная | Спокойный, ласковый | false | true |
| (uuid) | Луна | Игривая, энергичная | 1 год | Сибирская | Игривая, энергичная | true | true |
| (uuid) | Барсик | Дружелюбный, величественный | 2 года | Мейн-кун | Дружелюбный, величественный | false | false |
| (uuid) | Снежинка | Нежная, независимая | 2 года | Персидская | Нежная, независимая | true | true |

Биографии и imageUrl — по аналогии с мок-данными в Android-приложении.

Также заполни таблицу `news` тремя новостями.

### Плагины Ktor, которые необходимо подключить
- `ContentNegotiation` с `json()` (kotlinx.serialization)
- `Authentication` с JWT
- `StatusPages` — для единообразной обработки ошибок (все исключения → `{"error": "..."}`)
- `CallLogging` — логирование запросов
- `CORS` — разрешить все источники в dev-режиме

---

## MySQL — особенности

- Зависимость в `build.gradle.kts`: `implementation("com.mysql:mysql-connector-j:8.3.0")`
- MySQL не имеет нативного типа `UUID`. В Exposed использовать `varchar("id", 36)` и генерировать UUID на стороне сервера через `java.util.UUID.randomUUID().toString()`.
- Временная зона БД должна быть UTC — параметр `serverTimezone=UTC` в JDBC URL обязателен.
- Тип `TEXT` вместо `VARCHAR` для длинных полей (bio, description).
- `ENUM`-поля (status у бронирований) можно хранить как `VARCHAR(20)` — Exposed не поддерживает MySQL ENUM напрямую.

---

## Дополнительно

- Для эндпоинтов `GET /bookings/nearest` и `GET /bookings/my` текущий пользователь определяется из JWT (`sub` claim = userId).
- Для `POST /bookings` и `GET /donations` — аналогично.
- Все `booking_time` хранятся в UTC, передаются клиенту в формате ISO 8601 без временной зоны: `"2026-05-15T14:00:00"`. Форматирование в читаемый вид выполняется на Android-клиенте.
- `qr_code_url` в бронировании пока может быть `null` — генерация QR вне скопа данной задачи.
