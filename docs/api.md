# HTTP API

| Әдіс | Маршрут | Параметрлер |
|---|---|---|
| GET | `/` | HTML интерфейс |
| GET | `/api/data` | JSON: classes, students, teachers, grades, attendance, schedules, homework, logs |
| POST | `/api/add-student` | full_name, class_id, phone, email |
| POST | `/api/add-grade` | student_id, subject_id, teacher_id, grade, comment |
| POST | `/api/add-attendance` | student_id, status, reason |
| POST | `/api/add-homework` | class_id, subject_id, title, description, due_date |
| POST | `/api/delete-grade` | id |

POST параметрлері form-urlencoded. Нәтиже `ok` және қате болғанда `error` өрістері арқылы беріледі. Нақты кодта HTTP статус арқылы қателер бөлек жіктелмейді. `/api/data` тек шектеулі соңғы жазбаларды қайтарады (бағалар 100, қатысу 80, журнал 60).
