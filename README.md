# ProductSave — мобільний застосунок (Android)

Мобільний клієнт системи моніторингу умов зберігання швидкопсувних
продуктів. Реалізує функції з пункту 3.1d документа Vision & Scope:

* перегляд поточних показників температури та вологості зі складських сенсорів;
* отримання сповіщень про відхилення показників від нормативних значень;
* базові операції з даними про партії продукції (перегляд, створення,
  редагування, видалення).

## Стек

* Kotlin 2.1, мінімальний Android SDK **26 (Android 8.0)**, target SDK 35
* Jetpack Compose + Material 3
* Retrofit 2 + OkHttp 4 + kotlinx.serialization
* Coroutines + ViewModel + Navigation Compose
* WorkManager для фонового опитування серверу
* EncryptedSharedPreferences для збереження JWT-токена

## Структура

```
app/src/main/java/com/productsave/mobile/
├── data/
│   ├── api/             # Retrofit ApiService + OkHttp клієнт + AuthInterceptor
│   ├── model/           # DTO/моделі дзеркалять серверні Entities
│   ├── repository/      # Тонкі обгортки над ApiService з ApiResult
│   ├── AppContainer.kt  # Простий DI контейнер
│   └── TokenStore.kt    # Зашифроване сховище JWT + декод payload
├── notifications/
│   ├── AlertEvaluator.kt    # Порівняння останніх вимірів з нормами
│   ├── AlertNotifier.kt     # Створення Android-сповіщень
│   └── AlertWorker.kt       # WorkManager: опитування кожні 15 хв
└── ui/
    ├── theme/           # Material 3 кольори/типографіка
    ├── common/          # ScreenScaffold, LoadingState, Formatters
    ├── screen/
    │   ├── login/       # Авторизація за номером телефону
    │   ├── dashboard/   # Поточні показники + активні відхилення
    │   ├── measurements/# Стрічка вимірів з фільтром по сенсору
    │   ├── sensors/     # Перелік сенсорів складу
    │   ├── batches/     # Партії: список, створення, редагування
    │   ├── products/    # Каталог продуктів
    │   └── settings/    # Профіль, зміна паролю, вихід
    └── AppRoot.kt       # Навігація + bottom navigation
```

## Інтеграція з ProductSave API

Базова URL береться з `BuildConfig.BASE_URL` (`https://localhost:7082/`).

| Екран | Endpoint(и) |
|---|---|
| Login | `POST /api/auth/Login` |
| Зміна паролю | `POST /api/auth/ChangePassword` |
| Огляд / Виміри | `GET /api/Measurements`, `GET /api/Sensors`, `GET /api/Products`, `GET /api/Storages` |
| Сенсори | `GET /api/Sensors` |
| Продукти | `GET /api/Products` |
| Партії | `GET/POST/PUT/DELETE /api/Batches` |

Усі запити, окрім Login, додають заголовок `Authorization: Bearer <jwt>` через `AuthInterceptor`.

## Сповіщення про відхилення

Серверна частина в поточному релізі не виконує push-розсилку, тому застосунок
періодично (`PeriodicWorkRequest`, інтервал 15 хв — мінімально дозволений
WorkManager) тягне останні виміри й порівнює їх з нормативами продуктів:

* `|темп. - норма| > 4 °C` → попередження, `> 8 °C` → критичне
* `|вологість - норма| > 10 %` → попередження
* `light = false` → інформування про автономний режим сенсора

Сповіщення доставляються через `NotificationCompat` у канал
`productsave_alerts`. Після оновлення серверу до повноцінного push достатньо
підставити FCM-токен у профіль користувача та підмінити `AlertWorker`.

## Збірка

```
./gradlew :app:assembleDebug
```

APK з’явиться у `app/build/outputs/apk/debug/`. Для запуску:

```
adb install app/build/outputs/apk/debug/app-debug.apk
```

> Перед першим запуском перевірте, що змінні `BASE_URL` у
> `app/build.gradle.kts` відповідають URL вашого бекенду (за замовчуванням
> `https://localhost:7082/`). Для емулятора потрібен `adb reverse tcp:7082 tcp:7082`.
