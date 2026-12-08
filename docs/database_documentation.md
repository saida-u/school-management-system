# Деректер базасының құжаттамасы

PostgreSQL. Толық дамп бойынша 17 кесте, 22 FK, 17 PK (2 құрама), 2 CHECK және 4 аудит триггері.

| Кесте | Мақсаты | Бағандар | Дамптағы жолдар |
|---|---|---|---:|
| `activity_enrollments` | Үйірме мүшелері | `id`, `activity_id`, `student_id` | 0 |
| `attendance` | Қатысу | `id`, `student_id`, `date`, `status`, `reason` | 0 |
| `audit_logs` | Аудит журналы | `id`, `action_type`, `table_name`, `description`, `created_at` | 166 |
| `classes` | Сыныптар | `id`, `name`, `curator_id`, `room` | 4 |
| `extracurricular_activities` | Үйірмелер | `id`, `name`, `teacher_id`, `schedule_info` | 0 |
| `grades` | Бағалар | `id`, `student_id`, `subject_id`, `teacher_id`, `grade`, `comment`, `created_at` | 81 |
| `homework` | Үй тапсырмасы | `id`, `class_id`, `subject_id`, `title`, `description`, `due_date` | 4 |
| `homework_submissions` | Тапсырма нәтижесі | `id`, `homework_id`, `student_id`, `status`, `submitted_at` | 0 |
| `lessons` | Сабақтар | `id`, `schedule_id`, `topic`, `lesson_date` | 0 |
| `parents` | Ата-аналар | `id`, `full_name`, `phone`, `relation` | 80 |
| `payments` | Төлемдер | `id`, `student_id`, `amount`, `purpose`, `status`, `payment_date` | 0 |
| `schedules` | Кесте | `id`, `class_id`, `subject_id`, `teacher_id`, `day_of_week`, `start_time`, `room` | 5 |
| `student_parents` | Оқушы–ата-ана | `student_id`, `parent_id` | 80 |
| `students` | Оқушылар | `id`, `full_name`, `class_id`, `phone`, `email` | 80 |
| `subjects` | Пәндер | `id`, `name` | 10 |
| `teacher_subjects` | Мұғалім–пән | `teacher_id`, `subject_id` | 0 |
| `teachers` | Мұғалімдер | `id`, `full_name`, `phone`, `email`, `specialization`, `workload_hours` | 10 |

## Байланыстар
- `activity_enrollments.activity_id` → `extracurricular_activities.id`
- `activity_enrollments.student_id` → `students.id`
- `attendance.student_id` → `students.id`
- `classes.curator_id` → `teachers.id`
- `extracurricular_activities.teacher_id` → `teachers.id`
- `grades.student_id` → `students.id`
- `grades.subject_id` → `subjects.id`
- `grades.teacher_id` → `teachers.id`
- `homework.class_id` → `classes.id`
- `homework.subject_id` → `subjects.id`
- `homework_submissions.homework_id` → `homework.id`
- `homework_submissions.student_id` → `students.id`
- `lessons.schedule_id` → `schedules.id`
- `payments.student_id` → `students.id`
- `schedules.class_id` → `classes.id`
- `schedules.subject_id` → `subjects.id`
- `schedules.teacher_id` → `teachers.id`
- `student_parents.parent_id` → `parents.id`
- `student_parents.student_id` → `students.id`
- `students.class_id` → `classes.id`
- `teacher_subjects.subject_id` → `subjects.id`
- `teacher_subjects.teacher_id` → `teachers.id`

Екі көптен-көпке байланыс: student_parents және teacher_subjects. Баға 1–5; attendance.status тек Present, Absent, Late (NULL-ға бастапқы схема рұқсат етеді). PK және FK деректердің тұтастығын қолдайды. Жеке индекстер жаңа оқу материалдары ретінде қосылды. [ERD](erd.md) · [UML](uml.md).
