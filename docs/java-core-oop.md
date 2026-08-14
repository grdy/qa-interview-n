# Java Core + ООП — развёрнутый разбор для собеседования

Глубокая версия раздела «Java Core» из `qa-questions.md`: четыре столпа ООП на
примерах Java и ключевые слова, которые спрашивают почти на каждом собесе.

---

## 1. Четыре столпа ООП на Java

### 1.1 Инкапсуляция

Скрытие внутреннего состояния за публичным контрактом. Поля — `private`,
доступ — через методы с валидацией.

```java
public class Patient {
    private String name;
    private int age;

    public void setAge(int age) {
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("Некорректный возраст: " + age);
        }
        this.age = age;   // this — ссылка на текущий объект, различает поле и параметр
    }

    public int getAge() { return age; }
}
```

Что говорить на собесе: инкапсуляция ≠ «геттеры/сеттеры на всё». Смысл —
**инварианты объекта нельзя нарушить снаружи**. Если сеттер просто присваивает —
это нарушение инкапсуляции с лишним синтаксисом.

### 1.2 Наследование

`extends` (класс, одно наследование) / `implements` (интерфейсов — сколько
угодно). `super` — обращение к родителю.

```java
public class Appointment {
    protected LocalDateTime time;          // protected — виден наследникам
    public void cancel() { /* общая логика */ }
}

public class OnlineAppointment extends Appointment {
    private String videoLink;

    @Override                              // аннотация — страховка от опечатки в сигнатуре
    public void cancel() {
        super.cancel();                    // не дублируем родительскую логику
        // + отмена видеозвонка
    }
}
```

Ловушки:
- Конструкторы **не наследуются**, но вызываются по цепочке: `super(...)`
  неявно вставляется первой строкой любого конструктора.
- «Хрупкий базовый класс»: наследник ломается при изменении родителя →
  предпочитать композицию («has-a» вместо «is-a», когда is-a не очевиден).

### 1.3 Полиморфизм

Один интерфейс — много реализаций; выбор метода в runtime по фактическому типу
объекта (dynamic dispatch).

```java
List<Appointment> all = List.of(new OnlineAppointment(), new OfflineAppointment());
all.forEach(Appointment::cancel);   // у каждого — своя реализация cancel()
```

- **Compile-time полиморфизм** = overloading (разные параметры, выбор на
  компиляции).
- **Runtime полиморфизм** = overriding (та же сигнатура, выбор по объекту).
- Ловушка: overloading выбирается по **статическому** типу ссылки, overriding —
  по **динамическому** типу объекта.

```java
void print(Object o) { System.out.println("object"); }
void print(String s) { System.out.println("string"); }

Object o = "hello";
print(o);   // "object" — overload выбран по типу ССЫЛКИ на этапе компиляции
```

### 1.4 Абстракция

Выделяем «что умеет», прячем «как». Инструменты: `abstract class` и `interface`.

| | `abstract class` | `interface` |
|---|---|---|
| Состояние (поля) | да | нет (только `public static final` константы) |
| Конструктор | да | нет |
| Множественное | нет | да |
| Методы с реализацией | любые | только `default`/`static` (Java 8+) и `private` (Java 9+) |
| Когда | «базовый тип с общим состоянием» | «контракт/способность» (Comparable, Iterable) |

```java
interface Notifiable {
    void notify(String message);
    default void notifyUrgent(String message) {   // default-метод: эволюция интерфейса
        notify("URGENT: " + message);              // без поломки всех реализаций
    }
}
```

---

## 2. Модификаторы доступа — таблица (спрашивают всегда)

| Модификатор | Класс | Пакет | Наследники (другой пакет) | Весь мир |
|---|---|---|---|---|
| `private` | ✔ | ✖ | ✖ | ✖ |
| *(package-private, без модификатора)* | ✔ | ✔ | ✖ | ✖ |
| `protected` | ✔ | ✔ | ✔ (через наследование*) | ✖ |
| `public` | ✔ | ✔ | ✔ | ✔ |

\* важная тонкость: `protected`-член наследнику **в другом пакете** доступен
только через ссылку типа самого наследника, а не родителя:

```java
package a;
public class Base { protected int x = 1; }

package b;
public class Child extends Base {
    void demo() {
        this.x = 2;              // OK
        new Child().x = 3;       // OK
        // new Base().x = 4;     // ОШИБКА компиляции — через родительскую ссылку нельзя
    }
}
```

Тезисы для ответа:
- **package-private** — не «забытый public», а осознанный инструмент: API пакета
  виден только внутри него. Тесты в том же пакете (src/test) видят
  package-private — удобно для тестирования внутренностей без public-экспозиции.
- `private` + `final` поля — основа иммутабельных классов.
- Модификаторы верхнего уровня класса: только `public` или package-private
  (private/protected top-level классов не бывает — бывают у вложенных).

---

## 3. Ключевые слова — «классика собеса»

### 3.1 final / finally / finalize

```java
final class ImmutableConfig { }          // нельзя унаследоваться (String — final)
class Service {
    final int MAX_RETRIES = 3;           // константа (обычно + static)
    final List<String> log = new ArrayList<>();  // ССЫЛКА final, содержимое — нет!

    final void connect() { }             // нельзя переопределить в наследнике
}

try {
    // ...
} catch (IOException e) {
    // ...
} finally {
    resource.close();   // выполнится ВСЕГДА: и при return в try, и при исключении
}
```

Ловушки:
- `finally` не выполнится при `System.exit()`, падении JVM, `Thread.stop()`.
- `final` на ссылке запрещает переприсвоить ссылку, но **не делает объект
  иммутабельным** — `log.add(...)` легален.
- Переменная в лямбде должна быть final или **effectively final** (не
  переприсваивается после инициализации).
- `finalize()` — deprecated с Java 9, удалён в Java 18. GC вызовет его «когда-нибудь
  или никогда». Вместо — `try-with-resources` / `AutoCloseable` / Cleaner.

### 3.2 static

```java
class Counter {
    static int total = 0;        // одна копия на КЛАСС, не на объект
    int perInstance = 0;

    static int nextId() {        // вызывается без объекта: Counter.nextId()
        return ++total;
        // return perInstance;  // ОШИБКА: из static нет доступа к instance-членам (нет this)
    }

    static {                      // static-блок: выполняется один раз при загрузке класса
        // сложная инициализация static-полей
    }
}
```

- `static`-методы не полиморфны: «переопределение» static — это hiding, выбор по
  типу ссылки на этапе компиляции.
- `import static java.util.Objects.requireNonNull;` — статический импорт.

### 3.3 abstract

Класс нельзя инстанцировать, метод без тела обязывает наследников реализовать.
Класс с хотя бы одним abstract-методом обязан быть abstract. Нельзя сочетать
`abstract final` (противоречие: запрет наследования vs обязательное наследование).

### 3.4 this / super

- `this(...)` — вызов другого конструктора этого же класса (constructor chaining),
  только первой строкой.
- `super(...)` — вызов родительского конструктора, тоже только первой строкой.
- Значит `this()` и `super()` в одном конструкторе несовместимы.

### 3.5 synchronized / volatile (если зашли в многопоточку)

- `synchronized` — монитор на объекте/классе, взаимное исключение + видимость.
- `volatile` — видимость изменений между потоками, но **не атомарность**
  (`count++` под volatile всё равно гонка).

### 3.6 transient

Поле исключается из сериализации (`Serializable`). Типичный вопрос в пару к
`Serializable`.

### 3.7 instanceof + pattern matching (Java 16+)

```java
if (obj instanceof String s) {   // старый каст больше не нужен
    System.out.println(s.length());
}
```

---

## 4. Object и его методы — контракты

```java
public class Slot {
    private final LocalDateTime time;
    private final String doctorId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;                       // 1. рефлексивность, быстрый путь
        if (!(o instanceof Slot other)) return false;     // 2. тип + null в одном
        return time.equals(other.time) && doctorId.equals(other.doctorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(time, doctorId);              // те же поля, что в equals!
    }

    @Override
    public String toString() {
        return "Slot{" + doctorId + " @ " + time + "}";   // без чувствительных данных (ПДн!)
    }
}
```

Контракты, которые спросят:
- **equals**: рефлексивность, симметричность, транзитивность, консистентность,
  `equals(null) == false`.
- **hashCode**: равные объекты → равные хеши; вызван несколько раз на
  неизменном объекте → одинаковый результат; неравные объекты *могут* иметь
  равные хеши (коллизия — это нормально).
- Нарушил парность → объект «теряется» в `HashMap`/`HashSet` (см. `collections.md`).
- `clone()` — сломанный дизайн, не используем; копирование — конструктором/
  фабрикой.

---

## 5. Классика «на подумать» — String, пул, иммутабельность

```java
String a = "hi";
String b = "hi";
String c = new String("hi");

a == b        // true  — оба из пула строк (interning литералов)
a == c        // false — new всегда создаёт новый объект вне пула
a.equals(c)   // true
c.intern() == a  // true
```

Почему String иммутабельна (любимый «почему»): пул строк был бы невозможен,
hashCode кешируется (String — идеальный ключ HashMap), безопасность (пути,
пароли, класс-лоадер), потокобезопасность даром.

---

## 6. Шпаргалка «что упомянуть, чтобы ответ звучал сильно»

- Инкапсуляция → сказать про **инварианты**, а не про геттеры.
- Наследование → упомянуть «хрупкий базовый класс» и композицию.
- Полиморфизм → развести overload (compile-time, тип ссылки) и override
  (runtime, тип объекта), с примером.
- final → упомянуть, что final-ссылка ≠ иммутабельный объект.
- finally → try-with-resources как современная замена.
- equals/hashCode → контракт и последствия для HashMap.
- protected → тонкость доступа наследника в чужом пакете.
