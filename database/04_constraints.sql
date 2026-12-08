ALTER TABLE public.grades ADD CONSTRAINT grades_grade_check CHECK (grade BETWEEN 1 AND 5);
ALTER TABLE public.attendance ADD CONSTRAINT attendance_status_check CHECK (status IN ('Present','Absent','Late'));
