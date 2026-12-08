CREATE TABLE public.activity_enrollments (
    id SERIAL NOT NULL,
    activity_id integer,
    student_id integer
);

CREATE TABLE public.attendance (
    id SERIAL NOT NULL,
    student_id integer,
    date date DEFAULT CURRENT_DATE,
    status character varying(20),
    reason text
);

CREATE TABLE public.audit_logs (
    id SERIAL NOT NULL,
    action_type character varying(30) NOT NULL,
    table_name character varying(50) NOT NULL,
    description text NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE public.classes (
    id SERIAL NOT NULL,
    name character varying(50) NOT NULL,
    curator_id integer,
    room character varying(30)
);

CREATE TABLE public.extracurricular_activities (
    id SERIAL NOT NULL,
    name character varying(150),
    teacher_id integer,
    schedule_info character varying(100)
);

CREATE TABLE public.grades (
    id SERIAL NOT NULL,
    student_id integer,
    subject_id integer,
    teacher_id integer,
    grade integer,
    comment text,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE public.homework (
    id SERIAL NOT NULL,
    class_id integer,
    subject_id integer,
    title character varying(200),
    description text,
    due_date date
);

CREATE TABLE public.homework_submissions (
    id SERIAL NOT NULL,
    homework_id integer,
    student_id integer,
    status character varying(50),
    submitted_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE public.lessons (
    id SERIAL NOT NULL,
    schedule_id integer,
    topic character varying(200),
    lesson_date date DEFAULT CURRENT_DATE
);

CREATE TABLE public.parents (
    id SERIAL NOT NULL,
    full_name character varying(150) NOT NULL,
    phone character varying(40) NOT NULL,
    relation character varying(50)
);

CREATE TABLE public.payments (
    id SERIAL NOT NULL,
    student_id integer,
    amount numeric(10,2),
    purpose character varying(150),
    status character varying(40),
    payment_date date DEFAULT CURRENT_DATE
);

CREATE TABLE public.schedules (
    id SERIAL NOT NULL,
    class_id integer,
    subject_id integer,
    teacher_id integer,
    day_of_week character varying(30),
    start_time character varying(20),
    room character varying(30)
);

CREATE TABLE public.student_parents (
    student_id integer NOT NULL,
    parent_id integer NOT NULL
);

CREATE TABLE public.students (
    id SERIAL NOT NULL,
    full_name character varying(150) NOT NULL,
    class_id integer,
    phone character varying(40) NOT NULL,
    email character varying(100)
);

CREATE TABLE public.subjects (
    id SERIAL NOT NULL,
    name character varying(100) NOT NULL
);

CREATE TABLE public.teacher_subjects (
    teacher_id integer NOT NULL,
    subject_id integer NOT NULL
);

CREATE TABLE public.teachers (
    id SERIAL NOT NULL,
    full_name character varying(150) NOT NULL,
    phone character varying(40) NOT NULL,
    email character varying(100),
    specialization character varying(100),
    workload_hours integer DEFAULT 18
);
