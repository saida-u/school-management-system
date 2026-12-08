# CASE 20 SCHOOL MANAGEMENT SYSTEM (Орта мектеп жүйесі)
Пән: SQL және деректер қорын басқару
Кейс: Case 20 — School Management System (Орта мектеп жүйесі)
ДҚБЖ: PostgreSQL

## Жобаның мақсаты
Оқушыларды, мұғалімдерді, сыныптарды, пәндерді, бағаларды, сабаққа қатысуды, кестені және үй тапсырмаларын бір жерде басқару. SQL арқылы оқу көрсеткіштерін талдау және өзгерістерді аудит журналында сақтау.

## Жоба құрылымы

```text
school-management-system/
├── analytics/       # Талдау сұраныстары (5 SQL)
├── business_logic/  # CHECK, аудит, FK тексерулері
├── case/            # Кейс есебі (DOCX)
├── database/        # 6 SQL кезеңі + толық скрипт
├── docs/            # Талаптар, ERD, UML, API, нұсқаулық
├── presentation/    # Қорғау презентациясы (PPTX)
├── queries/         # 9 тақырыптық SQL файлы
├── results/         # CSV нәтижелер, демо скриншоттар
├── src/main/java/   # Main.java
├── .gitignore
├── pom.xml
└── README.md
```
## Міндетті кестелер — School Management System (17 кесте)

| № | Кесте атауы | Қызметі |
|---|---|---|
| 1 | `students` | Оқушылар |
| 2 | `teachers` | Мұғалімдер |
| 3 | `classes` | Сыныптар |
| 4 | `subjects` | Пәндер |
| 5 | `parents` | Ата-аналар |
| 6 | `student_parents` | Оқушылар мен ата-аналардың байланысы |
| 7 | `teacher_subjects` | Мұғалімдер мен пәндердің байланысы |
| 8 | `grades` | Оқушылардың бағалары |
| 9 | `attendance` | Сабаққа қатысу |
| 10 | `schedules` | Сабақ кестесі |
| 11 | `lessons` | Сабақтар |
| 12 | `homework` | Үй тапсырмалары |
| 13 | `homework_submissions` | Үй тапсырмаларының орындалуы |
| 14 | `payments` | Төлемдер |
| 15 | `extracurricular_activities` | Үйірмелер |
| 16 | `activity_enrollments` | Үйірмеге тіркелген оқушылар |
| 17 | `audit_logs` | Жүйедегі өзгерістер журналы |


## Орындаған
Уралбаева Саида 
