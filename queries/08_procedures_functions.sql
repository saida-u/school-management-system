CREATE OR REPLACE FUNCTION fn_student_avg(p_student_id integer) RETURNS numeric LANGUAGE sql STABLE AS $$ SELECT ROUND(AVG(grade),2) FROM grades WHERE student_id=p_student_id; $$;
CREATE OR REPLACE PROCEDURE sp_add_grade(p_student_id integer,p_subject_id integer,p_teacher_id integer,p_grade integer,p_comment text) LANGUAGE plpgsql AS $$ BEGIN INSERT INTO grades(student_id,subject_id,teacher_id,grade,comment) VALUES(p_student_id,p_subject_id,p_teacher_id,p_grade,p_comment); END; $$;
SELECT fn_student_avg(1);
BEGIN;
CALL sp_add_grade(1,1,1,5,'Demo');
ROLLBACK;
