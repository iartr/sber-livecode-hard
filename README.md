# Dark Vault — Banking App

Референсное банковское приложение для подготовки к Android System Design Interview.

## Скриншоты

| Авторизация | Регистрация | Дашборд | История | Перевод |
|:---:|:---:|:---:|:---:|:---:|
| <img src="screenshots/interview_1.png" width="180"> | <img src="screenshots/interview_2.png" width="180"> | <img src="screenshots/interview_3.png" width="180"> | <img src="screenshots/interview_4.png" width="180"> | <img src="screenshots/interview_5.png" width="180"> |

## Стек

| Категория | Технологии |
|---|---|
| Язык | Kotlin 2.0, Coroutines, Flow |
| UI | Jetpack Compose, Material 3 |
| DI | Dagger 2, Component Dependencies |
| Сеть | Retrofit, OkHttp, Kotlinx Serialization |
| БД | Room (Single Source of Truth) |
| Безопасность | EncryptedSharedPreferences, BiometricPrompt, AndroidKeyStore |
| Фоновые задачи | WorkManager |
| Навигация | Navigation Compose 2.8+ (type-safe routes) |
| Min SDK | 29 |

## Модули

```
app                  — точка входа, навигация, DI (AppComponent)
core/common          — общие модели и интерфейсы (Account, Money, ApiResult)
core/network         — Retrofit, API, JWT-перехватчики, TokenAuthenticator
core/security        — шифрованное хранилище токенов, SessionManager, BiometricHelper
core/database        — Room БД (accounts, transactions, pending_transfers)
core/ui              — общие Compose-компоненты, daggerViewModel helpers
feature/auth         — авторизация (логин/пароль + биометрия)
feature/accounts     — дашборд (счета, баланс, аналитика расходов)
feature/transactions — история транзакций (keyset-пагинация, поиск, фильтры)
feature/transfers    — переводы (offline-устойчивость через WorkManager)
```

## Архитектура

- **Clean Architecture**: Presentation -> Domain -> Data в каждой фиче
- **Dagger 2 с Component Dependencies**: AppComponent (@Singleton) + feature-компоненты
- **БД как единственный источник правды**: UI подписан на Room Flow, API пишет в Room
- **Два OkHttp-клиента**: Auth (только apikey) и Data (apikey + JWT + auto-refresh)
- **Offline-first переводы**: Room + UUID-идемпотентность + WorkManager

## Сборка

```bash
# Клонировать репозиторий
git clone <repo-url>

# Открыть в Android Studio и запустить Gradle Sync
# Проект соберётся с mock-данными (FakeApi) без backend
```

Для подключения к Supabase backend создайте файл `supabase.properties` в корне:

```properties
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_ANON_KEY=your-anon-key
```
