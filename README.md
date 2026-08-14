# QA Interview Prep — СберЗдоровье «QA AI-Продуктов (Java)»

## Что это за проект

Это набор материалов для подготовки к собеседованию на вакансию
[QA AI-Продуктов (Java)](https://hh.ru/vacancy/135082402).

Идея простая: в вакансии перечислен стек технологий (Java, JUnit 5, Rest Assured,
Selenide, Appium, SQL, тест-дизайн, тестирование AI). На собеседовании по каждой
теме будут задавать вопросы и, скорее всего, попросят написать немного кода.
В этом репозитории по каждой теме есть:

- короткие задачки с разбором — потренироваться руками;
- рабочие автотесты — можно запустить и посмотреть, как всё выглядит вживую;
- файл с вопросами и ответами — повторить теорию перед собеседованием.

Проект рассчитан на junior/middle QA-инженера, который в общих чертах знаком
с автоматизацией, но путается в терминах и хочет быстро закрыть пробелы.

## Стек вакансии → что тут лежит

| Тема из вакансии | Где разобрано |
|---|---|
| Java Core | `src/main/java/prep/javacore/CoreTasks.java` — 10 задач с разбором, тесты `CoreTasksTest` |
| JUnit 5 | Те же тесты: параметризация, `@DisplayName`, `assertThrows`, `assertAll` |
| Rest Assured / API | `src/test/java/prep/api/JsonPlaceholderApiTest.java` (стенд jsonplaceholder.typicode.com) |
| Selenide / UI | `src/test/java/prep/ui/` (стенд the-internet.herokuapp.com, Page Object) |
| Appium / Mobile | `src/test/java/prep/mobile/AndroidSampleAppiumTest.java` (скелет + разбор, исключён из прогона) |
| SQL (PostgreSQL/MySQL) | `sql/tasks_with_solutions.sql` — 8 задач с разбором, прогон через `sql/run.sh` |
| Тест-дизайн, снифферы, AI-testing | `docs/qa-questions.md` — вопросы и ответы по всему стеку |
| Java Core + ООП (углублённо) | `docs/java-core-oop.md` — 4 столпа ООП, модификаторы доступа, final/finally/static и др. |
| Коллекции | `docs/collections.md` — ArrayList, HashSet, TreeSet, HashMap: устройство, сложность, ловушки |
| Тестирование AI (углублённо) | `docs/ai-testing.md` — инварианты, LLM-as-judge, golden dataset, red-team, RAG |
| ИИ-инструменты и агенты | `docs/ai-tools.md` — практики работы с ИИ, топ кодовых агентов, самоэволюционирующие агенты |

Как пользоваться таблицей: смотрите тему из вакансии — идёте по указанному пути —
там лежит код с комментариями или markdown с разбором.

## Требования

Что должно быть установлено на машине:

- JDK 21 (`brew install openjdk@21`) — Java 21-й версии, на ней написан и запускается код.
- Maven (`brew install maven`) — сборщик, он сам скачает зависимости и запустит тесты.
- Chrome (для UI-тестов, Selenide сам скачает драйвер) — браузер, в котором будут
  кликаться UI-тесты. Драйвер под него Selenide подтянет автоматически, вручную
  ничего качать не надо.

## Запуск

```bash
export JAVA_HOME=/usr/local/opt/openjdk@21   # или свой JDK 21
cd qa-interview-prep

# Все тесты (Java Core + API + UI headless)
mvn test

# Только Java Core / API / UI
mvn test -Dtest=CoreTasksTest
mvn test -Dtest=JsonPlaceholderApiTest
mvn test -Dtest=TheInternetUiTest

# SQL-задачки (sqlite3, встроен в macOS)
bash sql/run.sh
```

Пара пояснений к командам:

- `mvn test` — прогоняет весь набор: задачки по Java Core, API-тесты и UI-тесты
  в фоновом режиме (headless — без открытия окна браузера).
- `mvn test -Dtest=ИмяКласса` — запускает один конкретный тестовый класс. Удобно,
  когда ковыряете одну тему и не хотите ждать весь прогон.
- `bash sql/run.sh` — запускает SQL-задачки на sqlite3. Он уже встроен в macOS,
  отдельную базу поднимать не нужно.

Appium-тест исключён из общего прогона намеренно: ему нужен Appium server плюс
эмулятор или реальное устройство. Без этого он упадёт. Как всё настроить —
написано в javadoc самого класса `AndroidSampleAppiumTest`.

## Структура

```
qa-interview-prep/
├── pom.xml
├── docs/
│   ├── qa-questions.md        # Q&A по всему стеку вакансии
│   ├── java-core-oop.md       # ООП + ключевые слова Java (углублённо)
│   ├── collections.md         # ArrayList / HashSet / TreeSet / HashMap
│   ├── ai-testing.md          # AI-тестирование с примерами (evals, red-team, RAG)
│   └── ai-tools.md            # практики ИИ-инструментов, топ агентов, самоэволюция
├── sql/
│   ├── schema.sql             # схема «клиника» + тестовые данные
│   ├── tasks_with_solutions.sql  # 8 SQL-задач с разбором
│   └── run.sh                 # прогон всех решений
└── src/
    ├── main/java/prep/javacore/CoreTasks.java
    └── test/java/prep/
        ├── javacore/CoreTasksTest.java
        ├── api/JsonPlaceholderApiTest.java
        ├── ui/{TheInternetUiTest, LoginPage}.java
        └── mobile/AndroidSampleAppiumTest.java  (@Disabled, требует девайс)
```

Пояснения к структуре:

- `pom.xml` — файл настроек Maven: какие библиотеки нужны проекту и как собираться.
- `docs/` — теория: вопросы-ответы и углублённые разборы тем.
- `sql/` — тренировка SQL: схема маленькой «клиники» с данными, задачи и скрипт запуска.
- `src/main/java/...` — код задачек (это решения).
- `src/test/java/...` — автотесты, которые эти решения проверяют, плюс API-, UI-
  и мобильные тесты.
