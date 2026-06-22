# Навигация по TODO для собеседования

Все вопросы помечены в коде как `TODO: [Interview — <Тема>] <№>. <Вопрос>`. Ниже — централизованный индекс по темам со ссылками `файл:строка`.

**Итого:** 63 вопроса по 12 темам + 3 практических задания (всего 66 меток).

---

## 1. ООП (5)

| № | Файл | Вопрос |
|---|---|---|
| 1 | [TokenProvider.kt:3](core/network/src/main/java/com/sber/systemdesigninterview/core/network/TokenProvider.kt#L3) | `SecureTokenStorage` реализует `TokenProvider`, который наследует `TokenReader` и `TokenWriter`. Какие принципы ООП применяются и зачем такая иерархия? |
| 2 | [TokenProvider.kt:6](core/network/src/main/java/com/sber/systemdesigninterview/core/network/TokenProvider.kt#L6) | Какой принцип ООП позволяет передать `SecureTokenStorage` туда, где ожидается `TokenReader`? |
| 3 | [SecureTokenStorage.kt:8](core/security/src/main/java/com/sber/systemdesigninterview/core/security/SecureTokenStorage.kt#L8) | Логировать каждую запись токена, не трогая `SecureTokenStorage` — какие варианты? |
| 4 | [SessionManager.kt:19](core/security/src/main/java/com/sber/systemdesigninterview/core/security/SessionManager.kt#L19) | При `logout()` нужно очищать Room-кэш и отменять pending-переводы в WorkManager — где разместить логику? |
| 5 | [TokenAuthenticator.kt:15](core/network/src/main/java/com/sber/systemdesigninterview/core/network/TokenAuthenticator.kt#L15) | `TokenAuthenticator` получает `TokenReader/TokenWriter/TokenRefresher/SessionInvalidator` через конструктор. Какой принцип ООП? Почему композиция лучше наследования для тестирования? |

## 2. Алгоритмы и структуры данных (6)

| № | Файл | Вопрос |
|---|---|---|
| 1 | [MerchantCategoryResolver.kt:9](feature/accounts/src/main/java/com/sber/systemdesigninterview/feature/accounts/domain/model/MerchantCategoryResolver.kt#L9) | `HashMap` для категоризации мерчантов — почему не `TreeMap`? Сложность lookup? |
| 2 | [MerchantCategoryResolver.kt:12](feature/accounts/src/main/java/com/sber/systemdesigninterview/feature/accounts/domain/model/MerchantCategoryResolver.kt#L12) | Если ключевых слов станет 10 000, изменится ли сложность? |
| 3 | [GetSpendingByCategoryUseCase.kt:47](feature/accounts/src/main/java/com/sber/systemdesigninterview/feature/accounts/domain/usecase/GetSpendingByCategoryUseCase.kt#L47) | Почему `LongArray` из двух элементов, а не `data class` с `amount`/`count`? |
| 4 | [ManualPagingTransactionRepository.kt:36](feature/transactions/src/main/java/com/sber/systemdesigninterview/feature/transactions/data/ManualPagingTransactionRepository.kt#L36) | Keyset-пагинация — почему не offset? Что бы пошло не так? |
| 5 | [ManualPagingTransactionRepository.kt:39](feature/transactions/src/main/java/com/sber/systemdesigninterview/feature/transactions/data/ManualPagingTransactionRepository.kt#L39) | Какой индекс нужен в Room, чтобы keyset WHERE работал эффективно? |
| 6 | [TransactionsViewModel.kt:70](feature/transactions/src/main/java/com/sber/systemdesigninterview/feature/transactions/presentation/TransactionsViewModel.kt#L70) | `.debounce(300)` перед поиском. Чем отличается от `sample/conflate` (Flow) и от `throttleFirst/throttleLatest` (RxJava)? |

## 3. SOLID (5)

| № | Файл | Вопрос |
|---|---|---|
| 1 | [SecurityModule.kt:59](core/security/src/main/java/com/sber/systemdesigninterview/core/security/SecurityModule.kt#L59) | `SecurityModule` биндит `SecureTokenStorage` к трём интерфейсам — избыточно? |
| 2 | [TokenAuthenticator.kt:12](core/network/src/main/java/com/sber/systemdesigninterview/core/network/TokenAuthenticator.kt#L12) | При отклонении токена вызывается `sessionInvalidator.invalidateSession()` — какой принцип SOLID? |
| 3 | [TransactionRepository.kt:7](feature/transactions/src/main/java/com/sber/systemdesigninterview/feature/transactions/domain/repository/TransactionRepository.kt#L7) | У `TransactionRepository` одна реализация — зачем интерфейс? |
| 4 | [TransactionsViewModel.kt:40](feature/transactions/src/main/java/com/sber/systemdesigninterview/feature/transactions/presentation/TransactionsViewModel.kt#L40) | `TransactionsViewModel` зависит от `ManualPagingTransactionRepository.Factory` (конкретный класс) — что нарушено? |
| 5 | [ApiResult.kt:8](core/common/src/main/java/com/sber/systemdesigninterview/core/common/ApiResult.kt#L8) | `ApiResult` — sealed class, обработка через `when` без `else`. Помогает это OCP или нарушает? Что произойдёт при добавлении нового подтипа? |

## 4. Kotlin (6)

| № | Файл | Вопрос |
|---|---|---|
| 1 | [Money.kt:6](core/common/src/main/java/com/sber/systemdesigninterview/core/common/Money.kt#L6) | `Money` — `@JvmInline value class`. Чем отличается от `data class` на уровне JVM? |
| 2 | [Money.kt:7](core/common/src/main/java/com/sber/systemdesigninterview/core/common/Money.kt#L7) | `Money` хранится внутри `data class` и в `Flow`/`List` — будет ли boxing? |
| 3 | [ApiResult.kt:3](core/common/src/main/java/com/sber/systemdesigninterview/core/common/ApiResult.kt#L3) | `ApiResult` — sealed class, `AuthError` — sealed interface. Когда что выбирать? |
| 4 | [ApiResult.kt:5](core/common/src/main/java/com/sber/systemdesigninterview/core/common/ApiResult.kt#L5) | `ApiResult.Error` наследует `ApiResult<Nothing>`. Почему `Nothing`? |
| 5 | [DaggerViewModel.kt:23](core/ui/src/main/java/com/sber/systemdesigninterview/core/ui/DaggerViewModel.kt#L23) | Здесь `inline` + `reified` + `crossinline`. Что будет, если убрать `inline`? |
| 6 | [Money.kt:10](core/common/src/main/java/com/sber/systemdesigninterview/core/common/Money.kt#L10) | `Money` переопределяет `operator fun plus/minus` и реализует `Comparable<Money>`. Что произойдёт с боксингом при вызове `compareTo` через интерфейс? Как вызвать `a + b` из Java? |

## 5. Многопоточка (6)

| № | Файл | Вопрос |
|---|---|---|
| 1 | [TokenAuthenticator.kt:26](core/network/src/main/java/com/sber/systemdesigninterview/core/network/TokenAuthenticator.kt#L26) | Зачем `Mutex` в `TokenAuthenticator`? Что произойдёт без него? |
| 2 | [TokenAuthenticator.kt:29](core/network/src/main/java/com/sber/systemdesigninterview/core/network/TokenAuthenticator.kt#L29) | Внутри `Mutex.withLock` проверяется `currentToken != usedToken`. Зачем? Какой паттерн? |
| 3 | [TokenAuthenticator.kt:41](core/network/src/main/java/com/sber/systemdesigninterview/core/network/TokenAuthenticator.kt#L41) | Почему `runBlocking` здесь допустим? |
| 4 | [ManualPagingTransactionRepository.kt:66](feature/transactions/src/main/java/com/sber/systemdesigninterview/feature/transactions/data/ManualPagingTransactionRepository.kt#L66) | `loadNextPage()` использует `tryLock()`, а `refresh()` — `withLock`. В чём разница? |
| 5 | [PendingTransferWorker.kt:25](feature/transfers/src/main/java/com/sber/systemdesigninterview/feature/transfers/data/PendingTransferWorker.kt#L25) | `PendingTransferWorker` обрабатывает переводы в цикле — последовательно или параллельно? |
| 6 | [TokenAuthenticator.kt:33](core/network/src/main/java/com/sber/systemdesigninterview/core/network/TokenAuthenticator.kt#L33) | `currentToken` — обычное поле, без `@Volatile` и `AtomicReference`. Безопасно ли его читать внутри `withLock`? Что изменится, если заменить `Mutex` на `synchronized`? |

## 6. Coroutines / Flow (6)

| № | Файл | Вопрос |
|---|---|---|
| 1 | [DashboardViewModel.kt:32](feature/accounts/src/main/java/com/sber/systemdesigninterview/feature/accounts/presentation/DashboardViewModel.kt#L32) | `combine` не эмитит, пока все 4 Flow не дадут значение. Что с этим делать при медленном источнике? |
| 2 | [DashboardViewModel.kt:52](feature/accounts/src/main/java/com/sber/systemdesigninterview/feature/accounts/presentation/DashboardViewModel.kt#L52) | Почему `WhileSubscribed(5_000)`, а не `Eagerly` или `Lazily`? |
| 3 | [TransactionsViewModel.kt:67](feature/transactions/src/main/java/com/sber/systemdesigninterview/feature/transactions/presentation/TransactionsViewModel.kt#L67) | Почему `flatMapLatest`, а не `flatMapConcat` или `flatMapMerge`? |
| 4 | [AuthViewModel.kt:52](feature/auth/src/main/java/com/sber/systemdesigninterview/feature/auth/presentation/AuthViewModel.kt#L52) | Почему `Channel` для навигации, а не `SharedFlow(replay=0)`? |
| 5 | [DashboardViewModel.kt:71](feature/accounts/src/main/java/com/sber/systemdesigninterview/feature/accounts/presentation/DashboardViewModel.kt#L71) | Почему `CancellationException` пробрасывается, а не глотается? |
| 6 | [AccountApi.kt:8](core/network/src/main/java/com/sber/systemdesigninterview/core/network/api/AccountApi.kt#L8) | `suspend fun` без явного `withContext(Dispatchers.IO)` — почему безопасно для main? На каком диспетчере исполняется Retrofit/Room? |

## 7. Android SDK (6)

| № | Файл | Вопрос |
|---|---|---|
| 1 | [MainActivity.kt:40](app/src/main/java/com/sber/systemdesigninterview/MainActivity.kt#L40) | `checkSessionTimeout()` в `onResume()` — почему не `onStart()`? |
| 2 | [SessionManager.kt:58](core/security/src/main/java/com/sber/systemdesigninterview/core/security/SessionManager.kt#L58) | `commit()`, а не `apply()` — почему? |
| 3 | [PendingTransferWorker.kt:15](feature/transfers/src/main/java/com/sber/systemdesigninterview/feature/transfers/data/PendingTransferWorker.kt#L15) | Почему `WorkManager`, а не корутина в `viewModelScope`? |
| 4 | [SecureTokenStorage.kt:11](core/security/src/main/java/com/sber/systemdesigninterview/core/security/SecureTokenStorage.kt#L11) | `EncryptedSharedPreferences` — что под капотом? |
| 5 | [AuthViewModel.kt:64](feature/auth/src/main/java/com/sber/systemdesigninterview/feature/auth/presentation/AuthViewModel.kt#L64) | `email` в `SavedStateHandle`, `password` в `MutableStateFlow` — почему по-разному? |
| 6 | [AndroidManifest.xml:5](app/src/main/AndroidManifest.xml#L5) | Какие настройки манифеста критичны для банковского приложения? |

## 8. Gradle (6)

| № | Файл | Вопрос |
|---|---|---|
| 1 | [app/build.gradle.kts:48](app/build.gradle.kts#L48) | В проекте 11 модулей с повторяющейся конфигурацией (compileSdk, jvmTarget, compose). Как устранить дублирование? |
| 2 | [core/network/build.gradle.kts:44](core/network/build.gradle.kts#L44) | Retrofit подключён через `api`. Какие модули пересоберутся при обновлении? Как `api` vs `implementation` влияет на incremental compilation и ABI? |
| 3 | [app/build.gradle.kts:75](app/build.gradle.kts#L75) | Dagger подключён через `ksp`, а не `kapt`. В чём разница? |
| 4 | [core/common/build.gradle.kts:1](core/common/build.gradle.kts#L1) | `core:common` подключён как android library, но не использует Android API. Можно ли заменить на `kotlin("jvm")`? Зачем? |
| 5 | [gradle/libs.versions.toml:1](gradle/libs.versions.toml#L1) | Version catalog (`libs.versions.toml`) vs `buildSrc`, `ext { }` или Composing Builds — что и когда выбирать? Где живёт сгенерированный аксессор? |
| 6 | [app/build.gradle.kts:25](app/build.gradle.kts#L25) | `isMinifyEnabled + proguardFiles` в release. Чем R8 отличается от ProGuard? Что может сломаться при `isMinifyEnabled = true`? |

## 9. Jetpack Compose (5)

| № | Файл | Вопрос |
|---|---|---|
| 1 | [AuthScreen.kt:65](feature/auth/src/main/java/com/sber/systemdesigninterview/feature/auth/presentation/AuthScreen.kt#L65) | `AuthScreen` принимает ViewModel, `AuthContent` — примитивы. Зачем разделение? |
| 2 | [AuthScreen.kt:77](feature/auth/src/main/java/com/sber/systemdesigninterview/feature/auth/presentation/AuthScreen.kt#L77) | `LaunchedEffect(Unit)` — почему `Unit` как ключ? Когда нужен другой? |
| 3 | [TransactionsScreen.kt:281](feature/transactions/src/main/java/com/sber/systemdesigninterview/feature/transactions/presentation/TransactionsScreen.kt#L281) | `key = { tx.id.value }` в `LazyColumn`. Что будет без `key`? |
| 4 | [TransactionsScreen.kt:295](feature/transactions/src/main/java/com/sber/systemdesigninterview/feature/transactions/presentation/TransactionsScreen.kt#L295) | `LaunchedEffect(transactions.size)` — почему `size` как ключ? |
| 5 | [TransactionsScreen.kt:65](feature/transactions/src/main/java/com/sber/systemdesigninterview/feature/transactions/presentation/TransactionsScreen.kt#L65) | Везде `collectAsStateWithLifecycle`, а не `collectAsState`. Почему? Как это связано со `stateIn(WhileSubscribed(...))` во ViewModel? |

## 10. Clean Architecture (4)

| № | Файл | Вопрос |
|---|---|---|
| 1 | [MakeTransferUseCase.kt:21](feature/transfers/src/main/java/com/sber/systemdesigninterview/feature/transfers/domain/usecase/MakeTransferUseCase.kt#L21) | `require()` и `cacheInvalidator.invalidate()` в UseCase, а не в Repository — почему? |
| 2 | [AuthRepository.kt:5](feature/auth/src/main/java/com/sber/systemdesigninterview/feature/auth/domain/repository/AuthRepository.kt#L5) | `AuthRepository` возвращает `Result<String>`, а не `LoginResponse` — что с маппингом? |
| 3 | [AccountMapper.kt:13](feature/accounts/src/main/java/com/sber/systemdesigninterview/feature/accounts/data/AccountMapper.kt#L13) | Данные проходят три слоя: `AccountDto → AccountEntity → Account`. Не избыточно ли? |
| 4 | [DashboardViewModel.kt:21](feature/accounts/src/main/java/com/sber/systemdesigninterview/feature/accounts/presentation/DashboardViewModel.kt#L21) | `DashboardViewModel` зависит от 5 UseCase-ов — это нормально или симптом? |

## 11. Presentation Pattern (5)

| № | Файл | Вопрос |
|---|---|---|
| 1 | [AuthViewModel.kt:32](feature/auth/src/main/java/com/sber/systemdesigninterview/feature/auth/presentation/AuthViewModel.kt#L32) | Почему `StateFlow`, а не `LiveData`? |
| 2 | [AuthViewModel.kt:144](feature/auth/src/main/java/com/sber/systemdesigninterview/feature/auth/presentation/AuthViewModel.kt#L144) | `toAuthUiError()` возвращает `AuthUiState.Error` с `UiText.StringResource`. Почему не строка? |
| 3 | [DashboardViewModel.kt:35](feature/accounts/src/main/java/com/sber/systemdesigninterview/feature/accounts/presentation/DashboardViewModel.kt#L35) | `DashboardState` — единый объект с 4 полями. Плюсы и минусы vs несколько `StateFlow`? |
| 4 | [AuthViewModel.kt:35](feature/auth/src/main/java/com/sber/systemdesigninterview/feature/auth/presentation/AuthViewModel.kt#L35) | ViewModel выставляет `StateFlow` + `Channel` для событий. Зачем разные примитивы? |
| 5 | [AuthViewModel.kt:38](feature/auth/src/main/java/com/sber/systemdesigninterview/feature/auth/presentation/AuthViewModel.kt#L38) | Мутации идут через `_state.value = ...` в 6 мест. Это MVI или MVVM? Что даст вынос в reducer `(state, action) -> state`? |

## 12. System Design (3)

| № | Файл | Вопрос |
|---|---|---|
| 1 | [NetworkModule.kt:39](core/network/src/main/java/com/sber/systemdesigninterview/core/network/NetworkModule.kt#L39) | Два `OkHttp`-клиента: Auth (только `apikey`) и Data (`apikey` + JWT). Почему два, а не один? |
| 2 | [AppComponent.kt:36](app/src/main/java/com/sber/systemdesigninterview/di/AppComponent.kt#L36) | `AppComponent` реализует 4 dependency-интерфейса. Что выиграли по сравнению с одним общим? |
| 3 | [MakeTransferUseCase.kt:35](feature/transfers/src/main/java/com/sber/systemdesigninterview/feature/transfers/domain/usecase/MakeTransferUseCase.kt#L35) | `CacheInvalidator` — простой trigger «обнови всё». Стратегии: TTL / write-through / write-back / event-driven с ETag / partial. Чем это связано с CAP? |

## 13. Практика (3)

Реализация `TransactionDetailViewModel` с экраном деталей и оспариванием транзакции.

| № | Файл | Задание |
|---|---|---|
| 1 | [TransactionDetailViewModel.kt:16](feature/transactions/src/main/java/com/sber/systemdesigninterview/feature/transactions/presentation/TransactionDetailViewModel.kt#L16) | Реализовать ViewModel: спроектировать state-машину экрана + механизм one-shot-сообщений, добавить загрузку с retry и оспаривание с правилами валидации |
| 2 | [TransactionsComponent.kt:8](feature/transactions/src/main/java/com/sber/systemdesigninterview/feature/transactions/di/TransactionsComponent.kt#L8) | DI: `TransactionDetailViewModel.Factory` уже добавлена — подключить через `daggerAssistedViewModel()` |
| 3 | [MainShell.kt:114](app/src/main/java/com/sber/systemdesigninterview/navigation/MainShell.kt#L114) | Навигация: добавить `composable<TransactionDetailRoute>` |

---

## Как пользоваться

### Android Studio TODO-панель
Стандартный паттерн `TODO` уже найдёт все 66 меток. Чтобы видеть группировку по темам, добавить кастомные паттерны:

`Settings → Editor → TODO → +` для каждой темы:
```
\bTODO:\s*\[Interview — ООП\].*
\bTODO:\s*\[Interview — Алгоритмы\].*
\bTODO:\s*\[Interview — SOLID\].*
\bTODO:\s*\[Interview — Kotlin\].*
\bTODO:\s*\[Interview — Многопоточка\].*
\bTODO:\s*\[Interview — Coroutines/Flow\].*
\bTODO:\s*\[Interview — Android SDK\].*
\bTODO:\s*\[Interview — Gradle\].*
\bTODO:\s*\[Interview — Compose\].*
\bTODO:\s*\[Interview — Clean Architecture\].*
\bTODO:\s*\[Interview — Presentation\].*
\bTODO:\s*\[Interview — System Design\].*
\bTODO:\s*\[Interview — Практика\].*
```

### Поиск через `Cmd+Shift+F`
- Все вопросы: `TODO: [Interview`
- По теме: `TODO: [Interview — Kotlin`
- По номеру в теме: `TODO: [Interview — Kotlin] 3.`
