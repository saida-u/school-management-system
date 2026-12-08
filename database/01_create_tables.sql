-- =========================================================
-- School Management System | PostgreSQL
-- Файл: database/01_create_tables.sql
-- 17 кесте, 17 бастапқы кілт, 22 сыртқы кілт.
-- Жаңа бос деректер базасында орындаңыз.
-- Орындау тәртібі: 01_create_tables.sql → 02_insert_data.sql → 03_constraints.sql.
-- Бұрынғы SQL дампын және басқа нұсқаларды осы файлдармен бірге орындамаңыз.
-- =========================================================

BEGIN;

-- 1. Мұғалімдер
CREATE TABLE public.teachers (
    id SERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    email VARCHAR(100),
    specialization VARCHAR(100),
    workload_hours INT DEFAULT 18
);

-- 2. Оқу пәндері
CREATE TABLE public.subjects (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

-- 3. Сыныптар
CREATE TABLE public.classes (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    curator_id INT REFERENCES public.teachers(id),
    room VARCHAR(30)
);

-- 4. Оқушылар
CREATE TABLE public.students (
    id SERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    class_id INT REFERENCES public.classes(id) ON DELETE CASCADE,
    phone VARCHAR(40) NOT NULL,
    email VARCHAR(100)
);

-- 5. Ата-аналар
CREATE TABLE public.parents (
    id SERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    relation VARCHAR(50)
);

-- 6. Оқушылар мен ата-аналардың байланысы
CREATE TABLE public.student_parents (
    student_id INT NOT NULL REFERENCES public.students(id) ON DELETE CASCADE,
    parent_id INT NOT NULL REFERENCES public.parents(id) ON DELETE CASCADE,
    PRIMARY KEY (student_id, parent_id)
);

-- 7. Мұғалімдер мен пәндердің байланысы
CREATE TABLE public.teacher_subjects (
    teacher_id INT NOT NULL REFERENCES public.teachers(id) ON DELETE CASCADE,
    subject_id INT NOT NULL REFERENCES public.subjects(id) ON DELETE CASCADE,
    PRIMARY KEY (teacher_id, subject_id)
);

-- 8. Оқушылардың бағалары
CREATE TABLE public.grades (
    id SERIAL PRIMARY KEY,
    student_id INT REFERENCES public.students(id) ON DELETE CASCADE,
    subject_id INT REFERENCES public.subjects(id) ON DELETE CASCADE,
    teacher_id INT REFERENCES public.teachers(id) ON DELETE CASCADE,
    grade INT CHECK (grade BETWEEN 1 AND 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 9. Сабаққа қатысу
CREATE TABLE public.attendance (
    id SERIAL PRIMARY KEY,
    student_id INT REFERENCES public.students(id) ON DELETE CASCADE,
    date DATE DEFAULT CURRENT_DATE,
    status VARCHAR(20) CHECK (status IN ('Present', 'Absent', 'Late')),
    reason TEXT
);

-- 10. Сабақ кестесі
CREATE TABLE public.schedules (
    id SERIAL PRIMARY KEY,
    class_id INT REFERENCES public.classes(id) ON DELETE CASCADE,
    subject_id INT REFERENCES public.subjects(id) ON DELETE CASCADE,
    teacher_id INT REFERENCES public.teachers(id) ON DELETE CASCADE,
    day_of_week VARCHAR(30),
    start_time VARCHAR(20),
    room VARCHAR(30)
);

-- 11. Өткізілген сабақтар
CREATE TABLE public.lessons (
    id SERIAL PRIMARY KEY,
    schedule_id INT REFERENCES public.schedules(id) ON DELETE CASCADE,
    topic VARCHAR(200),
    lesson_date DATE DEFAULT CURRENT_DATE
);

-- 12. Үй тапсырмалары
CREATE TABLE public.homework (
    id SERIAL PRIMARY KEY,
    class_id INT REFERENCES public.classes(id) ON DELETE CASCADE,
    subject_id INT REFERENCES public.subjects(id) ON DELETE CASCADE,
    title VARCHAR(200),
    description TEXT,
    due_date DATE
);

-- 13. Үй тапсырмаларының орындалуы
CREATE TABLE public.homework_submissions (
    id SERIAL PRIMARY KEY,
    homework_id INT REFERENCES public.homework(id) ON DELETE CASCADE,
    student_id INT REFERENCES public.students(id) ON DELETE CASCADE,
    status VARCHAR(50),
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 14. Төлемдер
CREATE TABLE public.payments (
    id SERIAL PRIMARY KEY,
    student_id INT REFERENCES public.students(id) ON DELETE CASCADE,
    amount NUMERIC(10,2),
    purpose VARCHAR(150),
    status VARCHAR(40),
    payment_date DATE DEFAULT CURRENT_DATE
);

-- 15. Үйірмелер мен секциялар
CREATE TABLE public.extracurricular_activities (
    id SERIAL PRIMARY KEY,
    name VARCHAR(150),
    teacher_id INT REFERENCES public.teachers(id),
    schedule_info VARCHAR(100)
);

-- 16. Оқушыларды үйірмелерге тіркеу
CREATE TABLE public.activity_enrollments (
    id SERIAL PRIMARY KEY,
    activity_id INT REFERENCES public.extracurricular_activities(id) ON DELETE CASCADE,
    student_id INT REFERENCES public.students(id) ON DELETE CASCADE
);

-- 17. Өзгерістер журналы
CREATE TABLE public.audit_logs (
    id SERIAL PRIMARY KEY,
    action_type VARCHAR(30) NOT NULL,
    table_name VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMIT;

-- Тексеру: құрылған кестелердің тізімі (күтілетін саны — 17).
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
ORDER BY table_name;
