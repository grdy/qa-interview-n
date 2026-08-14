# QA Interview Prep — СберЗдоровье «QA AI-Продуктов (Java)»

Проект для подготовки к собеседованию на вакансию
[QA AI-Продуктов (Java)](https://hh.ru/vacancy/135082402): базовые задачки
по стеку из вакансии с разбором + рабочие автотесты.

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

## Требования

- JDK 21 (`brew install openjdk@21`)
- Maven (`brew install maven`)
- Chrome (для UI-тестов, Selenide сам скачает драйвер)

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

Appium-тест исключён из прогона намеренно: ему нужен Appium server + эмулятор/девайс
(подробности — в javadoc класса).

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
