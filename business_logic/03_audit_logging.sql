-- Триггерді тексеру. ROLLBACK демо жазбаны және журналды өшіреді.
BEGIN;
INSERT INTO grades(student_id,subject_id,teacher_id,grade,comment) VALUES(1,1,1,5,'Audit demo');
SELECT * FROM audit_logs ORDER BY id DESC LIMIT 5;
ROLLBACK;
