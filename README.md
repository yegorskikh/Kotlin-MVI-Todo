# Todo MVI — учебный Android-проект


## Стек

- **Kotlin**
- **MVI** (Model-View-Intent) — ручная реализация без сторонних библиотек
- **Fragment + XML layouts** — классический подход к UI
- **ViewBinding** — типобезопасный доступ к view
- **Jetpack Navigation Component** — навигация между экранами
- **RecyclerView + ListAdapter** — список задач с DiffUtil
- **Jetpack Compose** — модальный BottomSheet внутри Fragment (смешанный UI)
- **Coroutines + Flow** — асинхронность и реактивный стейт
- **ViewModel** — переживает пересоздание Activity

## Архитектура MVI

### Файлы

| Файл | Роль |
|---|---|
| `mvi/TodoData.kt` | Wish, Effect, State, ViewState, SideEffect |
| `mvi/TodoActor.kt` | Бизнес-логика, возвращает `Flow<Effect>` |
| `mvi/TodoReducer.kt` | Чистая функция `(State, Effect) -> State` |
| `mvi/TodoFeature.kt` | MVI-движок, связывает Actor + Reducer + newsPublisher |
| `TodoViewStateMapper.kt` | Маппинг `State -> ViewState` |
| `TodoListViewModel.kt` | Android ViewModel, мост между UI и Feature |
| `TodoListFragment.kt` | UI: рендер ViewState + отправка Wish |
| `TodoAdapter.kt` | RecyclerView ListAdapter |
| `TaskDetailBottomSheet.kt` | BottomSheet с Compose UI внутри Fragment |

## Что за что отвечает

| | Одна фраза |
|---|---|
| **Wish** | *"Пользователь хочет это сделать"* |
| **Effect** | *"Вот что нужно изменить в данных"* |
| **State** | *"Вот как выглядят данные прямо сейчас"* |
| **ViewState** | *"Вот что показать пользователю на экране"* |
| **SideEffect** | *"Сделай это один раз и забудь"* |


## Функциональность

- Добавление задачи
- Удаление задачи нажатием на ✕ в строке
- Тап на задачу — открывается модальный BottomSheet (Compose)
- В модалке: кнопки **Выполнено** и **Удалить**
- Toast-уведомления о действии
