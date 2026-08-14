# Коллекции Java: ArrayList, HashSet, TreeSet, HashMap — разбор с примерами

То, что спрашивают на собесе почти гарантированно: устройство, сложность
операций, когда что выбирать и классические ловушки.

---

## 0. Общая карта (чтобы отвечать структурно)

```
Collection
├── List   — упорядоченные, дубликаты можно, доступ по индексу
│    ├── ArrayList      — динамический массив
│    └── LinkedList     — двусвязный список
├── Set    — без дубликатов
│    ├── HashSet        — хеш-таблица, порядка нет
│    ├── LinkedHashSet  — хеш-таблица + порядок вставки
│    └── TreeSet        — красно-чёрное дерево, отсортирован
└── Queue/Deque — очереди (ArrayDeque, PriorityQueue)

Map (отдельно, не Collection!)
├── HashMap        — хеш-таблица, порядка нет
├── LinkedHashMap  — порядок вставки (или доступа — основа LRU-кеша)
├── TreeMap        — отсортирован по ключу (NavigableMap)
└── ConcurrentHashMap — потокобезопасный
```

## 1. ArrayList

**Устройство:** массив `Object[]` + размер. При переполнении — новый массив
в ~1.5 раза больше и копирование (`Arrays.copyOf`).

**Сложность:**

| Операция | Сложность | Комментарий |
|---|---|---|
| `get(i)` / `set(i, x)` | O(1) | прямой доступ в массив |
| `add(x)` в конец | O(1) амортизированно | изредка O(n) на расширение |
| `add(i, x)` / `remove(i)` | O(n) | сдвиг хвоста через `System.arraycopy` |
| `contains(x)` | O(n) | линейный поиск по equals |

```java
List<String> names = new ArrayList<>();
names.add("Анна");
names.add("Борис");
names.get(0);                    // O(1)
names.add(1, "Вера");            // O(n): Борис сдвинулся
```

**Ловушки собеса:**

1. **Провал при бинарном старте:** `new ArrayList<>(1_000_000)` когда размер
   известен — убирает лог(n) перевыделений памяти.
2. **ConcurrentModificationException:**

```java
List<String> names = new ArrayList<>(List.of("Анна", "Борис", "Вера"));
for (String s : names) {          // итератор под капотом for-each
    if (s.startsWith("А")) names.remove(s);   // БУМ: modCount != expectedModCount
}
// Правильно:
names.removeIf(s -> s.startsWith("А"));       // или явный Iterator + it.remove()
```

Механика: итератор запоминает `modCount` при создании, структурное изменение
списка в обход итератора меняет его → fail-fast. Это **не** гарантия
потокобезопасности, а best-effort детект бага.

Тонкость, которую любят проверять: CME — *best-effort*, а не гарантия. Если
удалить **предпоследний** элемент (`[Анна, Борис]`, удалить «Анну»), цикл
завершится молча: `hasNext()` сравнивает `cursor != size` и после удаления они
совпали — `next()` с проверкой `modCount` просто не вызывается. Поэтому
пример выше берёт 3 элемента.

3. **ArrayList не потокобезопасен.** Варианты: `Collections.synchronizedList`,
   `CopyOnWriteArrayList` (много чтений, мало записей — каждая запись копирует
   массив), либо не шарить.
4. `List.of(...)` — **иммутабельный** список: `add` кинет
   `UnsupportedOperationException`. Частая ловушка после Java 9.
5. Внутри `ArrayList.toString`, `subList` — **view** на исходный список:
   изменения видны в обе стороны, структурное изменение оригинала ломает view.

## 2. HashSet

**Устройство:** обёртка над `HashMap`, где элемент — ключ, а значение —
константный объект-заглушка `PRESENT`. Всё про hashCode/equals применимо здесь.

**Сложность:** `add` / `contains` / `remove` — O(1) в среднем, O(n) при
катастрофических коллизиях (на деле с Java 8 — O(log n), см. treeification ниже).

```java
Set<String> seen = new HashSet<>();
seen.add("ivan");   // true — добавил
seen.add("ivan");   // false — уже есть, дубликат не добавлен, старое значение не тронуто
seen.contains("ivan");  // O(1)
```

**Ловушки:**

1. Дубликатность определяется парой `hashCode` + `equals`: сначала по хешу ищется
   бакет, внутри бакета — `equals` по цепочке. Сломал контракт — объект «не
   находится» (см. пример в `java-core-oop.md` §4).
2. **Мутация объекта ПОСЛЕ добавления в set:**

```java
Set<Slot> slots = new HashSet<>();
Slot s = new Slot(...);
slots.add(s);
s.setTime(later);        // хеш изменился!
slots.contains(s);       // false — ищем в новом бакете, а лежит в старом
slots.remove(s);         // false — удалить тоже не можем: утечка
```

Правило: в hash-коллекции кладут иммутабельные объекты или не трогают поля,
участвующие в equals/hashCode.

3. Порядок итерации **не определён** и меняется при росте таблицы. Нужен порядок
   вставки → `LinkedHashSet`.

## 3. TreeSet

**Устройство:** обёртка над `TreeMap` — красно-чёрное самобалансирующееся дерево.
Элементы отсортированы.

**Сложность:** `add` / `contains` / `remove` — O(log n) всегда (не «в среднем»).

```java
SortedSet<Integer> scores = new TreeSet<>(List.of(42, 7, 19, 7));
System.out.println(scores);            // [7, 19, 42] — отсортировано, дубль исчез
scores.first();                        // 7
scores.last();                         // 42

NavigableSet<Integer> nav = scores;    // навигация по диапазонам
nav.headSet(20);                       // [7, 19] — всё меньше 20
nav.floor(20);                         // 19 — ближайший ≤ 20
nav.ceiling(20);                       // 42 — ближайший ≥ 20
```

**Требование к элементам:** либо `Comparable` (естественный порядок), либо
`Comparator` в конструктор. Иначе — `ClassCastException` при вставке.

```java
record Patient(String name, int priority) {}
// new TreeSet<Patient>()  → ClassCastException: Patient не Comparable

Comparator<Patient> byPriority = Comparator.comparingInt(Patient::priority)
                                           .thenComparing(Patient::name);
Set<Patient> queue = new TreeSet<>(byPriority);   // OK
```

**Ловушки:**

1. **Согласованность comparator с equals:** TreeSet считает элементы равными,
   если `compare(a, b) == 0`, — `equals` вообще не вызывается! Компаратор,
   сравнивающий не все значимые поля, «схлопнет» разные объекты (поэтому выше
   `thenComparing(name)`).
2. `null` нельзя (NPE при сравнении), в отличие от HashSet (там один null можно).
3. Когда брать TreeSet, а не HashSet + сортировка: нужен **поддерживаемый**
   порядок и навигация (диапазоны, first/last, floor/ceiling), а не разовая
   сортировка. Разовая — дешевле `list.sort()`.

## 4. HashMap

**Устройство (Java 8+):** массив бакетов (по умолчанию 16, степени двойки).
Индекс бакета: `(n - 1) & hash` (битовая маска вместо %, поэтому размер —
степень двойки; `hash` — это «распределённый» hashCode: `h ^ (h >>> 16)`).
Коллизии — цепочка (связный список) в бакете; при длине цепочки **≥ 8** и
размере таблицы ≥ 64 цепочка превращается в **дерево** (treeification) →
худший случай O(log n) вместо O(n). При заполнении > capacity × loadFactor
(0.75) — удвоение таблицы и рехеширование.

```
hashCode() → hash() → (n-1) & hash → бакет → [equals по цепочке/дереву]
```

**Сложность:** `get`/`put`/`remove` — O(1) в среднем.

```java
Map<String, Integer> visits = new HashMap<>();
visits.put("ivan", 3);
visits.get("ivan");              // 3
visits.getOrDefault("petr", 0);  // 0 — без NPE
visits.merge("ivan", 1, Integer::sum);   // инкремент счётчика одной строкой
visits.computeIfAbsent("petr", k -> 0);  // ленивое создание
```

**Ловушки собеса:**

1. **`get` вернул null — это «нет ключа» или «значение null»?** HashMap
   разрешает один null-ключ (всегда бакет 0) и null-значения. Различать —
   `containsKey`. ConcurrentHashMap null'ы запрещает вообще.

2. **Почему ключ HashMap должен быть иммутабельным** — та же история, что у
   HashSet (§2, ловушка 2), но последствие больнее: ключ не находится →
   значение недостижимо, но память занята.

3. **String как ключ — идеален:** иммутабельна + **кеширует hashCode** (поле
   `hash` вычисляется лениво один раз) → повторные get не пересчитывают хеш.

4. **`merge` vs `put` vs `computeIfAbsent`** — уметь инкремент счётчика:
   `map.merge(k, 1, Integer::sum)`.

5. **Не потокобезопасна.** При конкурентном rehash в старых JDK были зацикливания;
   сейчас — потеря данных. Варианты: `ConcurrentHashMap` (сегментированные
   локи/CAS, atomic-операции `putIfAbsent`, `compute`), не `Collections.synchronizedMap`
   (один глобальный лок — узкое место).

6. **Порядок итерации не гарантирован** и меняется при рехешировании. Нужен
   порядок вставки → `LinkedHashMap`; LRU-кеш — `LinkedHashMap` с
   `accessOrder=true` + `removeEldestEntry` (классический follow-up вопрос!).

```java
Map<String, String> lru = new LinkedHashMap<>(16, 0.75f, true) {
    @Override
    protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
        return size() > 100;   // LRU-кеш на 100 записей
    }
};
```

## 5. Сводная таблица «что выбрать»

| Задача | Структура | Почему |
|---|---|---|
| Список, читаем по индексу | ArrayList | O(1) доступ, дешёвая память |
| Уникальные элементы, быстрый contains | HashSet | O(1) |
| Уникальные + порядок вставки | LinkedHashSet | O(1) + порядок |
| Уникальные + сортировка/диапазоны | TreeSet | O(log n), NavigableSet |
| Ключ → значение | HashMap | O(1) |
| Ключ → значение + порядок/LRU | LinkedHashMap | связный список поверх хеша |
| Ключ → значение + сортировка по ключу | TreeMap | красно-чёрное дерево |
| Ключ → значение из нескольких потоков | ConcurrentHashMap | CAS + пострайповые локи |

## 6. Мини-задачи, которыми проверяют понимание

```java
// 1. Частотный словарь слов — одна строка на merge
Map<String, Integer> freq = new HashMap<>();
for (String w : words) freq.merge(w, 1, Integer::sum);

// 2. Первый неповторяющийся символ — LinkedHashMap (порядок важен!)
Map<Character, Integer> cnt = new LinkedHashMap<>();
for (char c : s.toCharArray()) cnt.merge(c, 1, Integer::sum);
char first = cnt.entrySet().stream()
        .filter(e -> e.getValue() == 1).findFirst().get().getKey();

// 3. Top-K ближайших — TreeMap/TreeSet с навигацией вместо полной сортировки
```
