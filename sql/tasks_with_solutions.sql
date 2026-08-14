-- ============================================================================
-- SQL задачки с решениями. Каждая задача: формулировка + разбор + запрос.
-- Запуск: sqlite3 :memory: < sql/schema.sql, либо sql/run.sh прогоняет всё.
-- ============================================================================

-- Задача 1. Все завершённые приёмы с именем пациента и врача.
-- Разбор: базовый INNER JOIN двух таблиц. Вопрос на понимание, что INNER
-- отбрасывает строки без пары (пациент без приёмов сюда не попадёт).
SELECT a.started_at,
       p.full_name AS patient,
       d.full_name AS doctor,
       a.price_rub
FROM appointments a
JOIN patients p ON p.id = a.patient_id
JOIN doctors  d ON d.id = a.doctor_id
WHERE a.status = 'completed'
ORDER BY a.started_at;

-- Задача 2. Выручка по каждому врачу (только completed), по убыванию.
-- Разбор: GROUP BY + агрегат SUM. Частый follow-up: "а посчитать только
-- врачей с выручкой > 5000?" — это HAVING, не WHERE (агрегат фильтруется
-- после группировки).
SELECT d.full_name,
       d.specialty,
       SUM(a.price_rub) AS revenue
FROM appointments a
JOIN doctors d ON d.id = a.doctor_id
WHERE a.status = 'completed'
GROUP BY d.id, d.full_name, d.specialty
ORDER BY revenue DESC;

-- Задача 3. Пациенты БЕЗ приёмов вообще.
-- Разбор: классика на LEFT JOIN + IS NULL. Частая ошибка — фильтровать
-- в WHERE вместо корректного анти-джойна и потерять смысл LEFT JOIN.
SELECT p.full_name, p.city
FROM patients p
LEFT JOIN appointments a ON a.patient_id = p.id
WHERE a.id IS NULL;

-- Задача 4. Количество приёмов по статусам.
-- Разбор: GROUP BY по одному полю + COUNT. Внимание: COUNT(*) vs COUNT(col) —
-- второй не считает NULL. Здесь разницы нет, но вопрос любят задавать.
SELECT status, COUNT(*) AS cnt
FROM appointments
GROUP BY status
ORDER BY cnt DESC;

-- Задача 5. Второй по величине чек среди completed-приёмов.
-- Разбор: вопрос на DISTINCT (два приёма с одинаковой ценой — считаем цену
-- один раз) и LIMIT/OFFSET. Альтернатива — оконка DENSE_RANK.
SELECT DISTINCT price_rub
FROM appointments
WHERE status = 'completed'
ORDER BY price_rub DESC
LIMIT 1 OFFSET 1;

-- Задача 6. Пациенты с более чем одним completed-приёмом.
-- Разбор: HAVING после GROUP BY. Типовая проверка "повторные визиты".
SELECT p.full_name, COUNT(*) AS visits
FROM appointments a
JOIN patients p ON p.id = a.patient_id
WHERE a.status = 'completed'
GROUP BY p.id, p.full_name
HAVING COUNT(*) > 1
ORDER BY visits DESC;

-- Задача 7. По каждой специальности: доля no_show от всех приёмов.
-- Разбор: условная агрегация через SUM(CASE WHEN ...) — рабочая лошадка
-- QA-аналитики. В SQLite ROUND даёт float.
SELECT d.specialty,
       COUNT(*) AS total,
       SUM(CASE WHEN a.status = 'no_show' THEN 1 ELSE 0 END) AS no_shows,
       ROUND(100.0 * SUM(CASE WHEN a.status = 'no_show' THEN 1 ELSE 0 END) / COUNT(*), 1) AS no_show_pct
FROM appointments a
JOIN doctors d ON d.id = a.doctor_id
GROUP BY d.specialty;

-- Задача 8. Последний completed-приём каждого пациента (оконная функция).
-- Разбор: ROW_NUMBER в партиции пациента, берём rn = 1. Частый вопрос
-- "чем ROW_NUMBER отличается от RANK/DENSE_RANK" — RANK даёт одинаковые
-- номера при ничьей и дырки после, DENSE_RANK — без дырок.
SELECT patient, started_at, price_rub
FROM (
    SELECT p.full_name AS patient,
           a.started_at,
           a.price_rub,
           ROW_NUMBER() OVER (PARTITION BY a.patient_id ORDER BY a.started_at DESC) AS rn
    FROM appointments a
    JOIN patients p ON p.id = a.patient_id
    WHERE a.status = 'completed'
) t
WHERE rn = 1;
