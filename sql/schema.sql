-- Схема и данные для SQL-задачек (SQLite-совместимо).
-- Домен — клиника: пациенты, врачи, приёмы. Близко к продукту СберЗдоровья.

DROP TABLE IF EXISTS appointments;
DROP TABLE IF EXISTS doctors;
DROP TABLE IF EXISTS patients;

CREATE TABLE patients (
    id          INTEGER PRIMARY KEY,
    full_name   TEXT NOT NULL,
    birth_date  TEXT NOT NULL,          -- YYYY-MM-DD
    city        TEXT NOT NULL
);

CREATE TABLE doctors (
    id          INTEGER PRIMARY KEY,
    full_name   TEXT NOT NULL,
    specialty   TEXT NOT NULL,
    clinic      TEXT NOT NULL
);

CREATE TABLE appointments (
    id            INTEGER PRIMARY KEY,
    patient_id    INTEGER NOT NULL REFERENCES patients(id),
    doctor_id     INTEGER NOT NULL REFERENCES doctors(id),
    started_at    TEXT NOT NULL,        -- YYYY-MM-DD HH:MM
    status        TEXT NOT NULL,        -- scheduled / completed / cancelled / no_show
    price_rub     INTEGER NOT NULL
);

INSERT INTO patients (full_name, birth_date, city) VALUES
    ('Иванова Анна',   '1985-03-12', 'Москва'),
    ('Петров Игорь',   '1990-07-01', 'Москва'),
    ('Сидорова Ольга', '1978-11-25', 'Казань'),
    ('Кузнецов Павел', '2001-01-30', 'Москва'),
    ('Морозова Елена', '1965-06-14', 'Санкт-Петербург');

INSERT INTO doctors (full_name, specialty, clinic) VALUES
    ('Смирнов Алексей', 'Терапевт',  'Клиника на Арбате'),
    ('Волкова Мария',   'Кардиолог', 'Клиника на Арбате'),
    ('Егоров Дмитрий',  'Терапевт',  'Клиника на Тверской'),
    ('Захарова Нина',   'Невролог',  'Медцентр Север');

INSERT INTO appointments (patient_id, doctor_id, started_at, status, price_rub) VALUES
    (1, 1, '2026-07-01 10:00', 'completed', 2500),
    (1, 2, '2026-07-05 12:00', 'completed', 4000),
    (1, 2, '2026-08-01 12:00', 'scheduled', 4000),
    (2, 1, '2026-07-02 09:30', 'completed', 2500),
    (2, 3, '2026-07-03 15:00', 'cancelled', 2300),
    (3, 4, '2026-07-04 11:00', 'completed', 3500),
    (3, 4, '2026-07-18 11:00', 'no_show',   3500),
    (4, 1, '2026-07-06 10:30', 'completed', 2500),
    (4, 1, '2026-07-20 10:30', 'completed', 2500),
    (4, 2, '2026-08-10 09:00', 'scheduled', 4000);
-- У пациента 5 (Морозова) приёмов нет — нужен для LEFT JOIN задачки.
