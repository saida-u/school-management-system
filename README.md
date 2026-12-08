# 🏫 School Management System

Мектепті басқарудың ақпараттық жүйесі — PostgreSQL деректер базасы және Java веб-қосымшасы негізінде жасалған оқу жобасы.

## 🎯 Жобаның мақсаты
Оқушыларды, мұғалімдерді, сыныптарды, пәндерді, бағаларды, сабаққа қатысуды, кестені және үй тапсырмаларын бір жерде басқару. SQL арқылы оқу көрсеткіштерін талдау және өзгерістерді аудит журналында сақтау.

## 🛠 Технологиялар
- Java 17, Spark Java, Maven, JDBC, Gson
- PostgreSQL, SQL, PL/pgSQL, pgAdmin 4
- HTML, CSS, JavaScript
- Git және GitHub

## 📂 Жоба құрылымы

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

## 🗄 Деректер базасы
17 кесте, 22 FK, 17 PK, 2 CHECK шектеуі, 4 аудит триггері. `students`, `classes`, `teachers`, `subjects`, `parents`, `student_parents`, `teacher_subjects`, `grades`, `attendance`, `schedules`, `lessons`, `homework`, `homework_submissions`, `payments`, `extracurricular_activities`, `activity_enrollments`, `audit_logs`.

[ER диаграммасы](docs/erd.md) · [UML](docs/uml.md) · [Деректер базасының құжаттамасы](docs/database_documentation.md)

![ER diagram](docs/erd.png)

## ⚙️ Қолданылатын мүмкіндіктер
- Оқушылар мен мұғалімдер тізімі, оқушыны қосу.
- Электрондық журнал: баға қосу және жою.
- Қатысуды тіркеу, сабақ кестесін көрсету.
- Үй тапсырмасын қосу және көрсету.
- Аудит журналы.
- SQL: SELECT, WHERE, GROUP BY/HAVING, JOIN, ішкі сұраныс, CASE, UNION/INTERSECT/EXCEPT, терезелік функция, VIEW, INDEX, FUNCTION, PROCEDURE, транзакция.

## 📊 Нәтижелер
Анонимделген бастапқы SQL деректері: **80 оқушы, 10 мұғалім, 4 сынып, 10 пән, 81 баға, орташа баға 4.68**. 26 жазбада 4, 55 жазбада 5 бағасы бар. Қатысу кестесі бос; қатысу пайызын есептеу мүмкін емес.

[Талдау қорытындысы](results/analysis_summary.md) · [CSV нәтижелер](results/query_results/) · [Кейс есебі](case/School_Management_Case.docx) · [Презентация](presentation/School_Management_System.pptx)

## 🖥 Интерфейс
Төмендегі сурет — түпнұсқа HTML интерфейсі анонимделген деректермен браузерде көрсетілген демо, тірі PostgreSQL қосылымының дәлелі емес.

![Dashboard demo](results/screenshots/01_dashboard_demo.png)

## 🚀 Орнату және іске қосу (Windows)
1. Java 17, PostgreSQL, pgAdmin 4 және IntelliJ IDEA немесе Maven орнату.
2. pgAdmin 4 → Databases → Create → Database → `school_db` деп атау. Жаңа **бос** база ашу керек.
3. `school_db` → Query Tool → `database/school_db_ready.sql` файлын ашып, Execute (F5) басу. Бұл толық скрипт; оны орындаған соң бөлек 01–06 файлдарын қайта орындамаңыз. Немесе 01–06 файлдарын ретімен жеке орындаңыз.
4. IntelliJ IDEA-да осы репозиторийдің `pom.xml` файлын Maven жобасы ретінде ашу. Maven тәуелділіктері жүктелгенін күту.
5. Run → Edit Configurations → Main → Environment variables өрісіне `DB_USER=postgres;DB_PASSWORD=өзіңіздің_пароліңіз` енгізу. Порт 5432-ден өзгеше болса `DB_URL=jdbc:postgresql://127.0.0.1:5433/school_db` қосу.
6. `src/main/java/Main.java` → Run Main. Браузерде http://localhost:8080 ашу.

PowerShell және Maven арқылы балама тәсіл:

```powershell
$env:DB_USER = "postgres"
$env:DB_PASSWORD = Read-Host "PostgreSQL password"
mvn compile exec:java -Dexec.mainClass=Main
```

7. pgAdmin Query Tool арқылы `queries/` және `analytics/` файлдарын жеке орындау. `business_logic/` тексеру мысалдарын қарау.

[GitHub-қа жүктеу нұсқаулығы](docs/github_upload.md) · [API](docs/api.md)

## ⚠️ Маңызды ескертулер
- Бұл бастапқы жобаның GitHub-қа арналған көшірмесі. Жеке аттар, телефондар, email анонимделді. Құпиясөз кодтан алынды, жергілікті орта айнымалысы қажет. Сервер тек localhost-та тыңдайды.
- Түпнұсқадағы ықшам `schema.sql` толық Java интерфейсіне сай емес, сондықтан жария нұсқада 17 кестелі толық дамп негізінде SQL файлдары жасалды.
- Бастапқы UI-да кейбір сандар мен таңдаулар тұрақты мәндермен жазылған; олар ресми талдау нәтижесі емес. Кейбір кестелерге UI CRUD қосылмаған. Авторизация жоқ; өндірістік жүйе ретінде қолданбаңыз.
- Аналитикалық SELECT нәтижелері SQLite-тағы дамп көшірмесінде орындалды; бұл ортада PostgreSQL/Maven интеграциясы толық іске қосылған жоқ. SQL DDL және PL/pgSQL-ды өз компьютеріңізде тексеріңіз.

## 👩‍💻 Автор
Уралбаева Саида · Оқу жобасы
