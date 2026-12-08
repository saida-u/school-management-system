-- =========================================================
-- School Management System | PostgreSQL
-- Файл: database/02_insert_data.sql
-- Жеке деректері жасырылған бастапқы мәліметтер және үлгілік жазбалар
-- бұрын бос болған кестелер үшін. Барлық 17 кесте толтырылған.
-- 01_create_tables.sql файлынан кейін бір рет орындаңыз.
-- Орындау тәртібі: 01_create_tables.sql → 02_insert_data.sql → 03_constraints.sql.
-- Бұрынғы SQL дампын және басқа нұсқаларды осы файлдармен бірге орындамаңыз.
-- =========================================================

BEGIN;

-- 1. Мұғалімдер (бастапқы базадан алынған 10 жазба, жеке деректер жасырылған)
INSERT INTO public.teachers (id, full_name, phone, email, specialization, workload_hours) VALUES
(1, 'Мұғалім 1', '000-000-0001', 'teacher1@example.invalid', 'Алгебра және анализ бастамалары', 24),
(2, 'Мұғалім 2', '000-000-0002', 'teacher2@example.invalid', 'Информатика және бағдарламалау', 22),
(3, 'Мұғалім 3', '000-000-0003', 'teacher3@example.invalid', 'Физика және астрономия', 20),
(4, 'Мұғалім 4', '000-000-0004', 'teacher4@example.invalid', 'Қазақстан тарихы', 18),
(5, 'Мұғалім 5', '000-000-0005', 'teacher5@example.invalid', 'Ағылшын тілі (IELTS)', 26),
(6, 'Мұғалім 6', '000-000-0006', 'teacher6@example.invalid', 'Қазақ тілі мен әдебиеті', 22),
(7, 'Мұғалім 7', '000-000-0007', 'teacher7@example.invalid', 'Химия және биология', 19),
(8, 'Мұғалім 8', '000-000-0008', 'teacher8@example.invalid', 'География және экономика', 16),
(9, 'Мұғалім 9', '000-000-0009', 'teacher9@example.invalid', 'Дене шынықтыру және алғашқы әскери дайындық', 20),
(10, 'Мұғалім 10', '000-000-0010', 'teacher10@example.invalid', 'Орыс және әлем әдебиеті', 21);

-- 2. Пәндер (бастапқы базадан алынған 10 жазба)
INSERT INTO public.subjects (id, name) VALUES
(1, 'Алгебра және анализ бастамалары'),
(2, 'Информатика және бағдарламалау'),
(3, 'Физика'),
(4, 'Қазақстан тарихы'),
(5, 'Ағылшын тілі'),
(6, 'Қазақ тілі'),
(7, 'Химия'),
(8, 'География'),
(9, 'Дене шынықтыру'),
(10, 'Орыс әдебиеті');

-- 3. Сыныптар (бастапқы базадан алынған 4 жазба)
INSERT INTO public.classes (id, name, curator_id, room) VALUES
(1, 'Сынып A', 1, 'Кабинет 201'),
(2, 'Сынып B', 2, 'Кабинет 305'),
(3, 'Сынып E', 3, 'Кабинет 204'),
(4, 'Сынып D', 4, 'Кабинет 108');

-- 4. Оқушылар (80 жазба, әр сыныпта 20 оқушы)
-- Бастапқы ID мәндері және сыныптар бойынша бөлінуі сақталады.
INSERT INTO public.students (id, full_name, class_id, phone, email)
SELECT
    g,
    'Оқушы ' || g,
    1 + (g - 1) / 20,
    '000-000-' || LPAD(g::text, 4, '0'),
    'student' || g || '@example.invalid'
FROM generate_series(1, 80) AS g;

-- 5. Ата-аналар (80 жазба, жеке деректер жасырылған)
INSERT INTO public.parents (id, full_name, phone, relation)
SELECT
    g,
    'Ата-ана ' || g,
    '000-000-' || LPAD(g::text, 4, '0'),
    'Ата-ана'
FROM generate_series(1, 80) AS g;

-- 6. Оқушылар мен ата-аналардың байланысы (80 жазба)
INSERT INTO public.student_parents (student_id, parent_id)
SELECT s.id, p.id
FROM public.students s
JOIN public.parents p ON p.id = s.id;

-- 7. Мұғалімдер мен пәндердің байланысы (10 үлгілік жазба)
INSERT INTO public.teacher_subjects (teacher_id, subject_id)
SELECT t.id, sub.id
FROM public.teachers t
JOIN public.subjects sub ON sub.id = t.id;

-- 8. Бағалар (81 бастапқы жазба; мәндері мен күндері сақталған)
INSERT INTO public.grades (id, student_id, subject_id, teacher_id, grade, comment, created_at)
SELECT
    g,
    g,
    1 + (g % 10),
    1 + (g % 10),
    CASE WHEN g % 3 = 0 THEN 4 ELSE 5 END,
    'Сабақта өте жақсы жауап берді',
    TIMESTAMP '2026-11-19 11:18:43.029074'
FROM generate_series(1, 80) AS g;

INSERT INTO public.grades (id, student_id, subject_id, teacher_id, grade, comment, created_at)
VALUES (81, 1, 1, 1, 5, 'Сабақта өте жақсы жауап берді', TIMESTAMP '2026-11-19 11:36:57.618091');

-- 9. Сабаққа қатысу (400 үлгілік жазба, 5 оқу күні)
INSERT INTO public.attendance (student_id, date, status, reason)
SELECT
    s.id,
    DATE '2026-11-16' + d,
    CASE
        WHEN (s.id + d) % 11 = 0 THEN 'Absent'
        WHEN (s.id + d) % 7 = 0 THEN 'Late'
        ELSE 'Present'
    END,
    CASE
        WHEN (s.id + d) % 11 = 0 THEN 'Дәлелді себеппен'
        WHEN (s.id + d) % 7 = 0 THEN 'Кешігу'
        ELSE NULL
    END
FROM public.students s
CROSS JOIN generate_series(0, 4) AS d
ORDER BY s.id, d;

-- 10. Сабақ кестесі (бастапқы базадан алынған 5 жазба)
INSERT INTO public.schedules (id, class_id, subject_id, teacher_id, day_of_week, start_time, room) VALUES
(1, 1, 1, 1, 'Дүйсенбі', '08:30 - 09:15', 'Кабинет 201'),
(2, 1, 2, 2, 'Сейсенбі', '09:25 - 10:10', 'Кабинет 305'),
(3, 2, 2, 2, 'Дүйсенбі', '08:30 - 09:15', 'Кабинет 305'),
(4, 3, 3, 3, 'Сәрсенбі', '10:25 - 11:10', 'Кабинет 204'),
(5, 4, 4, 4, 'Бейсенбі', '08:30 - 09:15', 'Кабинет 108');

-- 11. Өткізілген сабақтар (20 үлгілік жазба, 4 апта)
INSERT INTO public.lessons (schedule_id, topic, lesson_date)
SELECT
    sc.id,
    sub.name || ': тақырып ' || (w + 1),
    DATE '2026-11-02' + w * 7 +
        CASE sc.day_of_week
            WHEN 'Дүйсенбі' THEN 0
            WHEN 'Сейсенбі' THEN 1
            WHEN 'Сәрсенбі' THEN 2
            WHEN 'Бейсенбі' THEN 3
            WHEN 'Жұма' THEN 4
            ELSE 0
        END
FROM public.schedules sc
JOIN public.subjects sub ON sub.id = sc.subject_id
CROSS JOIN generate_series(0, 3) AS w
ORDER BY sc.id, w;

-- 12. Үй тапсырмалары (бастапқы базадан алынған 4 жазба)
INSERT INTO public.homework (id, class_id, subject_id, title, description, due_date) VALUES
(1, 1, 1, 'Туынды және алғашқы функция', '№145–152 есептерді шығару, ТЖБ-ға дайындалу', '2026-11-21'),
(2, 2, 2, 'PostgreSQL деректер базасының архитектурасы', 'pgAdmin жүйесінде триггерлер мен байланысқан кестелерді құру', '2026-11-22'),
(3, 3, 3, 'Электродинамика және Ом заңдары', '№4 зертханалық жұмысты қорғау', '2026-11-21'),
(4, 4, 4, 'Қазақстанның индустриялануы', 'Талдау эссесін дайындау', '2026-11-23');

-- 13. Үй тапсырмаларының орындалуы (80 үлгілік жазба)
-- Оқушылар тек өз сыныбының тапсырмаларын алады.
INSERT INTO public.homework_submissions (homework_id, student_id, status, submitted_at)
SELECT
    h.id,
    s.id,
    CASE
        WHEN s.id % 9 = 0 THEN 'NotSubmitted'
        WHEN s.id % 5 = 0 THEN 'Late'
        ELSE 'Submitted'
    END,
    CASE
        WHEN s.id % 9 = 0 THEN NULL
        WHEN s.id % 5 = 0 THEN h.due_date + INTERVAL '1 day 12 hours'
        ELSE h.due_date - INTERVAL '1 day' + INTERVAL '12 hours'
    END
FROM public.homework h
JOIN public.students s ON s.class_id = h.class_id
ORDER BY h.id, s.id;

-- 14. Төлемдер (160 үлгілік жазба, әр оқушыға 2 төлем)
INSERT INTO public.payments (student_id, amount, purpose, status, payment_date)
SELECT
    s.id,
    CASE m WHEN 1 THEN 5000.00 ELSE 2500.00 END,
    CASE m WHEN 1 THEN 'Мектептегі тамақтану' ELSE 'Оқу материалдары' END,
    CASE
        WHEN (s.id + m) % 13 = 0 THEN 'Pending'
        ELSE 'Paid'
    END,
    CASE
        WHEN (s.id + m) % 13 = 0 THEN NULL
        ELSE DATE '2026-11-01' + (s.id % 15)
    END
FROM public.students s
CROSS JOIN generate_series(1, 2) AS m
ORDER BY s.id, m;

-- 15. Үйірмелер мен секциялар (6 үлгілік жазба)
INSERT INTO public.extracurricular_activities (name, teacher_id, schedule_info) VALUES
('Робототехника', 2, 'Дүйсенбі 15:00'),
('Математика үйірмесі', 1, 'Сейсенбі 15:00'),
('Ағылшын тілінде сөйлесу клубы', 5, 'Сәрсенбі 15:00'),
('Спорт секциясы', 9, 'Бейсенбі 16:00'),
('Жас химик', 7, 'Жұма 15:00'),
('Әдебиет клубы', 10, 'Жұма 16:00');

-- 16. Үйірмелерге тіркелу (80 үлгілік жазба)
INSERT INTO public.activity_enrollments (activity_id, student_id)
SELECT 1 + ((s.id - 1) % 6), s.id
FROM public.students s
ORDER BY s.id;

-- 17. Өзгерістер журналы (166 бастапқы және 400 үлгілік жазба)
-- Триггерлер деректер енгізілгеннен кейін 03_constraints.sql файлында қосылады.
INSERT INTO public.audit_logs (id, action_type, table_name, description, created_at)
SELECT g, 'INSERT', 'students', 'Жазба қосылды, ID=' || g,
       TIMESTAMP '2026-11-19 11:18:43.029074'
FROM generate_series(1, 80) AS g;

INSERT INTO public.audit_logs (id, action_type, table_name, description, created_at)
SELECT g + 80, 'INSERT', 'grades', 'Жазба қосылды, ID=' || g,
       TIMESTAMP '2026-11-19 11:18:43.029074'
FROM generate_series(1, 80) AS g;

INSERT INTO public.audit_logs (id, action_type, table_name, description, created_at)
SELECT g + 160, 'INSERT', 'homework', 'Жазба қосылды, ID=' || g,
       TIMESTAMP '2026-11-19 11:18:43.029074'
FROM generate_series(1, 4) AS g;

INSERT INTO public.audit_logs (id, action_type, table_name, description, created_at) VALUES
(165, 'UPDATE', 'students', 'Жазба жаңартылды, ID=1', '2026-11-19 11:29:50.290967'),
(166, 'INSERT', 'grades', 'Жазба қосылды, ID=81', '2026-11-19 11:36:57.618091');

INSERT INTO public.audit_logs (id, action_type, table_name, description, created_at)
SELECT 166 + a.id, 'INSERT', 'attendance', 'Жазба қосылды, ID=' || a.id,
       TIMESTAMP '2026-11-26 12:00:00'
FROM public.attendance a;

-- ID мәндерін қолмен енгізгеннен кейін SERIAL реттілігін сәйкестендіру.
SELECT setval(pg_get_serial_sequence('public.teachers', 'id'), MAX(id))
FROM public.teachers;
SELECT setval(pg_get_serial_sequence('public.subjects', 'id'), MAX(id))
FROM public.subjects;
SELECT setval(pg_get_serial_sequence('public.classes', 'id'), MAX(id))
FROM public.classes;
SELECT setval(pg_get_serial_sequence('public.students', 'id'), MAX(id))
FROM public.students;
SELECT setval(pg_get_serial_sequence('public.parents', 'id'), MAX(id))
FROM public.parents;
SELECT setval(pg_get_serial_sequence('public.grades', 'id'), MAX(id))
FROM public.grades;
SELECT setval(pg_get_serial_sequence('public.schedules', 'id'), MAX(id))
FROM public.schedules;
SELECT setval(pg_get_serial_sequence('public.homework', 'id'), MAX(id))
FROM public.homework;
SELECT setval(pg_get_serial_sequence('public.audit_logs', 'id'), MAX(id))
FROM public.audit_logs;

COMMIT;

-- Барлық 17 кестедегі жазбалар санын тексеру.
WITH table_counts AS (
SELECT 'teachers' AS table_name, COUNT(*) AS actual_count, 10 AS expected_count FROM public.teachers
UNION ALL
SELECT 'subjects' AS table_name, COUNT(*) AS actual_count, 10 AS expected_count FROM public.subjects
UNION ALL
SELECT 'classes' AS table_name, COUNT(*) AS actual_count, 4 AS expected_count FROM public.classes
UNION ALL
SELECT 'students' AS table_name, COUNT(*) AS actual_count, 80 AS expected_count FROM public.students
UNION ALL
SELECT 'parents' AS table_name, COUNT(*) AS actual_count, 80 AS expected_count FROM public.parents
UNION ALL
SELECT 'student_parents' AS table_name, COUNT(*) AS actual_count, 80 AS expected_count FROM public.student_parents
UNION ALL
SELECT 'teacher_subjects' AS table_name, COUNT(*) AS actual_count, 10 AS expected_count FROM public.teacher_subjects
UNION ALL
SELECT 'grades' AS table_name, COUNT(*) AS actual_count, 81 AS expected_count FROM public.grades
UNION ALL
SELECT 'attendance' AS table_name, COUNT(*) AS actual_count, 400 AS expected_count FROM public.attendance
UNION ALL
SELECT 'schedules' AS table_name, COUNT(*) AS actual_count, 5 AS expected_count FROM public.schedules
UNION ALL
SELECT 'lessons' AS table_name, COUNT(*) AS actual_count, 20 AS expected_count FROM public.lessons
UNION ALL
SELECT 'homework' AS table_name, COUNT(*) AS actual_count, 4 AS expected_count FROM public.homework
UNION ALL
SELECT 'homework_submissions' AS table_name, COUNT(*) AS actual_count, 80 AS expected_count FROM public.homework_submissions
UNION ALL
SELECT 'payments' AS table_name, COUNT(*) AS actual_count, 160 AS expected_count FROM public.payments
UNION ALL
SELECT 'extracurricular_activities' AS table_name, COUNT(*) AS actual_count, 6 AS expected_count FROM public.extracurricular_activities
UNION ALL
SELECT 'activity_enrollments' AS table_name, COUNT(*) AS actual_count, 80 AS expected_count FROM public.activity_enrollments
UNION ALL
SELECT 'audit_logs' AS table_name, COUNT(*) AS actual_count, 566 AS expected_count FROM public.audit_logs
)
SELECT table_name, actual_count, expected_count,
       actual_count = expected_count AS is_correct
FROM table_counts;

-- Тексеру: сыныптар бойынша орташа баға (бастапқы бағалар сақталған).
SELECT c.name AS class_name, COUNT(DISTINCT s.id) AS students_count,
       ROUND(AVG(g.grade), 2) AS average_grade
FROM public.classes c
JOIN public.students s ON s.class_id = c.id
LEFT JOIN public.grades g ON g.student_id = s.id
GROUP BY c.id, c.name
ORDER BY c.id;

-- Тексеру: сабаққа қатысу мәртебелері бойынша.
SELECT status, COUNT(*) AS total
FROM public.attendance
GROUP BY status
ORDER BY status;

-- Тексеру: үй тапсырмаларының орындалу нәтижелері.
SELECT status, COUNT(*) AS total
FROM public.homework_submissions
GROUP BY status
ORDER BY status;

-- Тексеру: мәртебелер бойынша төлем сомалары (теңге).
SELECT status, COUNT(*) AS total, SUM(amount) AS total_amount
FROM public.payments
GROUP BY status
ORDER BY status;

-- Тексерудің күтілетін нәтижелері (сынақ деректері бойынша есептелген):
-- Сабаққа қатысу: Absent = 35, Late = 51, Present = 314.
-- Үй тапсырмалары: Late = 15, NotSubmitted = 8, Submitted = 57.
-- Төлемдер: Paid = 148 жазба, 555000 KZT, Pending = 12 жазба, 45000 KZT.
-- Барлық 17 кестедегі жазбалардың жалпы саны: 1676.
