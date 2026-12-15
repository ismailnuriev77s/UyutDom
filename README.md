# УютДом — мобильное приложение для аренды квартир (Android / Kotlin)

Учебный индивидуальный проект для экзамена.  
Приложение позволяет искать квартиры в аренду с гибкими фильтрами и сортировкой, добавлять варианты в избранное, публиковать собственные объявления (включая выбор фото из галереи), записываться на просмотр с локальными уведомлениями и просматривать цены в рублях, долларах или евро по курсу ЦБ РФ.

---

## 1. Экраны приложения (7 окон)

1. **Каталог (`CatalogScreen`)** — поиск по городу, району или адресу, быстрые фильтры по комнатам, переключатель валют (`RUB / USD / EUR`), адаптивная сетка карточек квартир и добавление в избранное.
2. **Фильтры и сортировка (`FilterScreen`)** — выбор города, диапазон цены с валидацией, количество комнат, удобства (Wi-Fi, животные, парковка, балкон, кондиционер) и 5 вариантов сортировки.
3. **Детали квартиры (`ApartmentDetailScreen`)** — фото, характеристики, описание, удобства, карточка владельца с кнопкой звонка (`Intent.ACTION_DIAL`), редактирование/удаление своих объявлений.
4. **Запись на просмотр (`BookViewingScreen`)** — форма записи с проверкой полей, быстрым выбором даты/времени и отправкой локального уведомления-напоминания (`POST_NOTIFICATIONS` для Android 13+).
5. **Избранное (`FavoritesScreen`)** — список сохранённых квартир и пустое состояние с переходом в каталог.
6. **Публикация / редактирование объявления (`AddListingScreen`)** — форма добавления квартиры с валидацией, выбором фото через системный Android Photo Picker (`PickVisualMedia`) или готовых интерьеров.
7. **Профиль и управление (`ProfileScreen`)** — статистика, ручное обновление курса валют с API ЦБ РФ, переключение темы (Светлая / Тёмная / Системная), вкладки «Мои объявления» и «Запланированные просмотры».

---

## 2. Архитектура и структура проекта (MVVM)

Проект разделён на понятные слои по паттерну **MVVM + Repository**:

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Точка входа, Navigation Compose, BottomBar / NavigationRail
├── data/
│   ├── local/
│   │   ├── ApartmentEntity.kt       # Таблица квартир (Room @Entity)
│   │   ├── ViewingRequestEntity.kt  # Таблица записей на просмотр (Room @Entity)
│   │   ├── ApartmentDao.kt          # SQL-запросы к таблице квартир (Flow + suspend)
│   │   ├── ViewingDao.kt            # SQL-запросы к записям на просмотр
│   │   ├── AppDatabase.kt           # База данных Room
│   │   ├── DatabaseSeed.kt          # Начальные 8 квартир при первом запуске
│   │   └── UserPreferencesDataStore.kt # Настройки (валюта, тема, кэш курсов)
│   ├── remote/
│   │   └── CurrencyApiService.kt    # Retrofit-клиент для API ЦБ РФ (daily_json.js)
│   └── repository/
│       └── ApartmentRepository.kt   # Единый источник данных для ViewModel
├── domain/
│   ├── ApartmentModels.kt           # Модели фильтров, форм, валют и сортировок
│   ├── ApartmentFilterEngine.kt     # Логика фильтрации и сортировки списка
│   ├── ListingValidator.kt          # Логика валидации форм и диапазона цен
│   └── PriceFormatter.kt            # Конвертация валют и форматирование текста
├── notifications/
│   └── ViewingNotificationHelper.kt # Локальные уведомления о просмотре
└── ui/
    ├── components/
    │   └── ApartmentCard.kt         # Переиспользуемая карточка квартиры
    ├── screens/                     # 7 Compose-экранов приложения
    ├── theme/                       # Material 3 тема (Цвета, Шрифты, Формы)
    └── viewmodel/
        └── ApartmentViewModel.kt    # Управление состоянием экрана (StateFlow)
```

---

## 3. Используемые технологии

- **Язык:** Kotlin
- **UI:** Jetpack Compose + Material Design 3 (поддержка светлой и тёмной темы, `enableEdgeToEdge`)
- **Навигация:** Jetpack Navigation Compose (`NavHost`, `NavigationBar` / `NavigationRail`)
- **Локальная БД:** Room (`@Entity`, `@Dao`, `Flow`) + DataStore Preferences
- **Сеть (внешний API):** Retrofit 2 + Moshi (`https://www.cbr-xml-daily.ru/daily_json.js`) с кэшированием на случай отсутствия интернета
- **Изображения:** Coil (`AsyncImage`) + Android Photo Picker (`PickVisualMedia`, без лишних разрешений к памяти)
- **Уведомления:** `NotificationCompat` + `NotificationChannel`
- **Тесты:** JUnit 4 + Robolectric (`ApartmentFilterEngineTest`, `ListingValidatorTest`, `PriceFormatterTest`, `ExampleRobolectricTest`)

---

## 4. Как открыть и запустить в Android Studio (по шагам)

1. Откройте **Android Studio** -> **File -> Open** и выберите корневую папку проекта.
2. Дождитесь завершения синхронизации **Gradle Sync** (зависимости подтянутся автоматически).
3. Подключите Android-телефон по USB (с включённой «Отладкой по USB») или создайте эмулятор в **Device Manager** (API 24+).
4. Нажмите зелёную кнопку **Run 'app'** (`Shift + F10`).
5. Для запуска юнит-тестов откройте панель **Gradle** или выполните в терминале:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
6. Чтобы собрать установочный **APK** для сдачи: в меню Android Studio выберите **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**. Готовый файл появится в `app/build/outputs/apk/debug/app-debug.apk`.
