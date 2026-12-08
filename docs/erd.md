# ER диаграммасы

Байланыстар толық PostgreSQL дампынан алынды.

```mermaid
erDiagram
    activity_enrollments {
        int id PK
        int activity_id FK
        int student_id FK
    }
    attendance {
        int id PK
        int student_id FK
        date date
        string status
        string reason
    }
    audit_logs {
        int id PK
        string action_type
        string table_name
        string description
        timestamp created_at
    }
    classes {
        int id PK
        string name
        int curator_id FK
        string room
    }
    extracurricular_activities {
        int id PK
        string name
        int teacher_id FK
        string schedule_info
    }
    grades {
        int id PK
        int student_id FK
        int subject_id FK
        int teacher_id FK
        int grade
        string comment
        timestamp created_at
    }
    homework {
        int id PK
        int class_id FK
        int subject_id FK
        string title
        string description
        date due_date
    }
    homework_submissions {
        int id PK
        int homework_id FK
        int student_id FK
        string status
        timestamp submitted_at
    }
    lessons {
        int id PK
        int schedule_id FK
        string topic
        date lesson_date
    }
    parents {
        int id PK
        string full_name
        string phone
        string relation
    }
    payments {
        int id PK
        int student_id FK
        decimal amount
        string purpose
        string status
        date payment_date
    }
    schedules {
        int id PK
        int class_id FK
        int subject_id FK
        int teacher_id FK
        string day_of_week
        string start_time
        string room
    }
    student_parents {
        int student_id PK, FK
        int parent_id PK, FK
    }
    students {
        int id PK
        string full_name
        int class_id FK
        string phone
        string email
    }
    subjects {
        int id PK
        string name
    }
    teacher_subjects {
        int teacher_id PK, FK
        int subject_id PK, FK
    }
    teachers {
        int id PK
        string full_name
        string phone
        string email
        string specialization
        int workload_hours
    }
    extracurricular_activities o|--o{ activity_enrollments : activity_id
    students o|--o{ activity_enrollments : student_id
    students o|--o{ attendance : student_id
    teachers o|--o{ classes : curator_id
    teachers o|--o{ extracurricular_activities : teacher_id
    students o|--o{ grades : student_id
    subjects o|--o{ grades : subject_id
    teachers o|--o{ grades : teacher_id
    classes o|--o{ homework : class_id
    subjects o|--o{ homework : subject_id
    homework o|--o{ homework_submissions : homework_id
    students o|--o{ homework_submissions : student_id
    schedules o|--o{ lessons : schedule_id
    students o|--o{ payments : student_id
    classes o|--o{ schedules : class_id
    subjects o|--o{ schedules : subject_id
    teachers o|--o{ schedules : teacher_id
    parents ||--o{ student_parents : parent_id
    students ||--o{ student_parents : student_id
    classes o|--o{ students : class_id
    subjects ||--o{ teacher_subjects : subject_id
    teachers ||--o{ teacher_subjects : teacher_id
```
