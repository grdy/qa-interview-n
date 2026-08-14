package prep.javacore;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static prep.javacore.CoreTasks.*;

/**
 * Тесты на Java Core задачки — заодно демонстрируют возможности JUnit 5,
 * которые спрашивают на собесе: @ParameterizedTest, @CsvSource, @ValueSource,
 * assertThrows, assertAll, @DisplayName, группировка ассертов.
 */
class CoreTasksTest {

    // ---------- FizzBuzz ----------

    @Test
    @DisplayName("FizzBuzz: базовый сценарий 1..15")
    void fizzBuzzBasic() {
        List<String> r = fizzBuzz(15);
        assertEquals("1", r.get(0));
        assertEquals("Fizz", r.get(2));      // 3
        assertEquals("Buzz", r.get(4));      // 5
        assertEquals("FizzBuzz", r.get(14)); // 15 — ловушка порядка условий
    }

    // ---------- Палиндром ----------

    @ParameterizedTest(name = "\"{0}\" — палиндром")
    @ValueSource(strings = {"А роза упала на лапу Азора", "racecar", "A man, a plan, a canal: Panama", "  "})
    @DisplayName("Палиндромы: позитивные кейсы")
    void palindromePositive(String s) {
        assertTrue(isPalindrome(s));
    }

    @ParameterizedTest(name = "\"{0}\" — не палиндром")
    @ValueSource(strings = {"hello", "abc"})
    @DisplayName("Палиндромы: негативные кейсы")
    void palindromeNegative(String s) {
        assertFalse(isPalindrome(s));
    }

    @Test
    @DisplayName("Палиндром: null -> false (edge case)")
    void palindromeNull() {
        assertFalse(isPalindrome(null));
    }

    // ---------- Частота слов ----------

    @Test
    @DisplayName("Частота слов: регистронезависимый подсчёт")
    void wordFreq() {
        Map<String, Integer> f = wordFrequency("Кот кот, СОБАКА! кот?");
        assertAll(
                () -> assertEquals(3, f.get("кот")),
                () -> assertEquals(1, f.get("собака")),
                () -> assertEquals(2, f.size())
        );
    }

    // ---------- Two Sum ----------

    @ParameterizedTest
    @CsvSource({
            "'2,7,11,15', 9,  0, 1",
            "'3,2,4',     6,  1, 2",
            "'3,3',       6,  0, 1"   // дубликаты — одинаковые значения, разные индексы
    })
    @DisplayName("Two Sum: находит пару индексов")
    void twoSumFound(String arr, int target, int i, int j) {
        int[] nums = java.util.Arrays.stream(arr.split(",")).mapToInt(Integer::parseInt).toArray();
        assertArrayEquals(new int[]{i, j}, twoSum(nums, target));
    }

    @Test
    @DisplayName("Two Sum: нет решения -> исключение")
    void twoSumNotFound() {
        assertThrows(IllegalArgumentException.class, () -> twoSum(new int[]{1, 2}, 10));
    }

    // ---------- Первая уникальная буква ----------

    @ParameterizedTest
    @CsvSource({"leetcode, 0", "loveleetcode, 2", "aabb, -1"})
    @DisplayName("Первый уникальный символ")
    void firstUnique(String s, int expected) {
        assertEquals(expected, firstUniqueChar(s));
    }

    // ---------- Анаграммы ----------

    @ParameterizedTest
    @CsvSource({"listen, silent, true", "rat, car, false", "a, a, true", "ab, a, false"})
    @DisplayName("Анаграммы")
    void anagrams(String a, String b, boolean expected) {
        assertEquals(expected, isAnagram(a, b));
    }

    // ---------- Дедупликация ----------

    @Test
    @DisplayName("Дедупликация сохраняет порядок первого вхождения")
    void dedupKeepsOrder() {
        assertEquals(List.of(3, 1, 2), dedup(List.of(3, 1, 3, 2, 1, 3)));
    }

    // ---------- Фибоначчи ----------

    @ParameterizedTest
    @CsvSource({"0, 0", "1, 1", "2, 1", "7, 13", "10, 55", "50, 12586269025"})
    @DisplayName("Фибоначчи итеративно")
    void fibonacci(int n, long expected) {
        assertEquals(expected, fib(n));
    }

    @Test
    @DisplayName("Фибоначчи: отрицательный n -> исключение")
    void fibNegative() {
        assertThrows(IllegalArgumentException.class, () -> fib(-1));
    }

    // ---------- Разворот слов ----------

    @Test
    @DisplayName("Разворот слов: лишние пробелы схлопываются")
    void reverseWordsTest() {
        assertEquals("qa world hello", reverseWords("  hello   world qa "));
        assertNull(reverseWords(null));
    }

    // ---------- MinStack ----------

    @Test
    @DisplayName("MinStack: min() всегда за O(1)")
    void minStack() {
        MinStack st = new MinStack();
        st.push(5); st.push(3); st.push(7); st.push(3);
        assertEquals(3, st.min());
        st.pop(); // сняли вторую тройку
        assertEquals(3, st.min());
        st.pop(); st.pop(); // сняли 7 и первую тройку
        assertEquals(5, st.min());
    }

    @Test
    @DisplayName("MinStack: min() на пустом стеке -> исключение")
    void minStackEmpty() {
        assertThrows(NoSuchElementException.class, () -> new MinStack().min());
    }
}
