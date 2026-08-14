package prep.javacore;

import java.util.*;

/**
 * Java Core задачки, которые регулярно спрашивают на собеседованиях QA (Java).
 * К каждой задаче — сигнатура, краткий разбор подхода в javadoc, тесты в src/test.
 */
public class CoreTasks {

    /**
     * Задача 1. FizzBuzz.
     * Числа 1..n: кратные 3 -> "Fizz", 5 -> "Buzz", 15 -> "FizzBuzz", иначе само число.
     * Разбор: проверка делимости на 15 должна идти ПЕРВОЙ (или использовать &&),
     * иначе "15" превратится в "Fizz". Классическая ловушка порядка условий.
     */
    public static List<String> fizzBuzz(int n) {
        List<String> out = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            if (i % 15 == 0) out.add("FizzBuzz");
            else if (i % 3 == 0) out.add("Fizz");
            else if (i % 5 == 0) out.add("Buzz");
            else out.add(String.valueOf(i));
        }
        return out;
    }

    /**
     * Задача 2. Палиндром.
     * Является ли строка палиндромом (игнорируем регистр и не-буквы/цифры).
     * Разбор: два указателя с концов к середине, O(n) по времени, O(1) по памяти.
     * На собеседовании обязательно уточнить: регистр? пробелы/знаки? пустая строка?
     */
    public static boolean isPalindrome(String s) {
        if (s == null) return false;
        int l = 0, r = s.length() - 1;
        while (l < r) {
            while (l < r && !Character.isLetterOrDigit(s.charAt(l))) l++;
            while (l < r && !Character.isLetterOrDigit(s.charAt(r))) r--;
            if (Character.toLowerCase(s.charAt(l)) != Character.toLowerCase(s.charAt(r))) return false;
            l++;
            r--;
        }
        return true;
    }

    /**
     * Задача 3. Частота слов.
     * Вернуть Map: слово -> сколько раз встречается (регистронезависимо).
     * Разбор: HashMap + merge/getOrDefault. Если просят "топ-3 по частоте" —
     * сортировка entry по value (или PriorityQueue для больших объёмов).
     */
    public static Map<String, Integer> wordFrequency(String text) {
        Map<String, Integer> freq = new HashMap<>();
        if (text == null || text.isBlank()) return freq;
        for (String w : text.toLowerCase().split("[^\\p{L}\\p{N}]+")) {
            if (!w.isEmpty()) freq.merge(w, 1, Integer::sum);
        }
        return freq;
    }

    /**
     * Задача 4. Two Sum.
     * Найти индексы двух чисел, дающих в сумме target. Ровно одно решение.
     * Разбор: вместо O(n^2) перебора — один проход с HashMap:
     * для каждого x ищем target-x среди уже увиденных. O(n).
     */
    public static int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> seen = new HashMap<>(); // значение -> индекс
        for (int i = 0; i < nums.length; i++) {
            Integer j = seen.get(target - nums[i]);
            if (j != null) return new int[]{j, i};
            seen.put(nums[i], i);
        }
        throw new IllegalArgumentException("Решения нет");
    }

    /**
     * Задача 5. Первая неповторяющаяся буква.
     * Вернуть индекс первого символа, встречающегося один раз, или -1.
     * Разбор: два прохода — сначала считаем частоты, потом ищем первую с частотой 1.
     * LinkedHashMap сохранит порядок, но и два прохода по строке — тоже O(n).
     */
    public static int firstUniqueChar(String s) {
        Map<Character, Integer> freq = new LinkedHashMap<>();
        for (char c : s.toCharArray()) freq.merge(c, 1, Integer::sum);
        for (int i = 0; i < s.length(); i++) {
            if (freq.get(s.charAt(i)) == 1) return i;
        }
        return -1;
    }

    /**
     * Задача 6. Анаграммы.
     * Являются ли две строки анаграммами (одинаковый набор букв).
     * Разбор: либо сортировка char[] (O(n log n)), либо подсчёт частот (O(n)).
     * equals строк НЕ подходит — порядок букв разный.
     */
    public static boolean isAnagram(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) return false;
        int[] cnt = new int[65536];
        for (char c : a.toCharArray()) cnt[c]++;
        for (char c : b.toCharArray()) if (--cnt[c] < 0) return false;
        return true;
    }

    /**
     * Задача 7. Удалить дубликаты из списка, сохранив порядок.
     * Разбор: LinkedHashSet — O(n), порядок вставки сохранён.
     * Частый follow-up: "а если порядок не важен?" — обычный HashSet.
     */
    public static <T> List<T> dedup(List<T> in) {
        return new ArrayList<>(new LinkedHashSet<>(in));
    }

    /**
     * Задача 8. Фибоначчи итеративно.
     * Разбор: рекурсивный вариант F(n)=F(n-1)+F(n-2) — O(2^n), на собесе его
     * просят написать, а потом обязательно спросят "что с ним не так".
     * Итеративный — O(n). long переполняется после F(92) — тоже любимый вопрос.
     */
    public static long fib(int n) {
        if (n < 0) throw new IllegalArgumentException("n >= 0");
        long a = 0, b = 1;
        for (int i = 0; i < n; i++) {
            long t = a + b;
            a = b;
            b = t;
        }
        return a;
    }

    /**
     * Задача 9. Развернуть строку пословно.
     * "hello world qa" -> "qa world hello".
     * Разбор: split + обратный порядок. Обратить внимание на множественные пробелы
     * и trim — типичные edge cases, о которых спросят.
     */
    public static String reverseWords(String s) {
        if (s == null) return null;
        String[] words = s.trim().split("\\s+");
        Collections.reverse(Arrays.asList(words));
        return String.join(" ", words);
    }

    /**
     * Задача 10. Стек с min() за O(1).
     * Разбор: классика. Храним параллельный стек минимумов — на push кладём
     * min(новое, текущий минимум), на pop снимаем с обоих.
     */
    public static class MinStack {
        private final Deque<Integer> data = new ArrayDeque<>();
        private final Deque<Integer> mins = new ArrayDeque<>();

        public void push(int v) {
            data.push(v);
            mins.push(mins.isEmpty() ? v : Math.min(v, mins.peek()));
        }

        public int pop() {
            mins.pop();
            return data.pop();
        }

        public int min() {
            if (mins.isEmpty()) throw new NoSuchElementException("стек пуст");
            return mins.peek();
        }

        public int size() { return data.size(); }
    }
}
