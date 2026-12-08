SELECT id, grade, CASE WHEN grade=5 THEN 'Excellent' WHEN grade=4 THEN 'Good' WHEN grade=3 THEN 'Satisfactory' ELSE 'Needs improvement' END AS category FROM grades ORDER BY id;
-- Оқу мысалы: транзакция соңында барлық өзгеріс кері қайтады.
BEGIN;
INSERT INTO students(full_name,class_id,phone,email) VALUES ('Demo test',1,'000','test@example.invalid');
UPDATE students SET email='updated@example.invalid' WHERE email='test@example.invalid';
DELETE FROM students WHERE email='updated@example.invalid';
ROLLBACK;
