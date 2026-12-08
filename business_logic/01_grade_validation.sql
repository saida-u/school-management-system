-- CHECK шектеуін көру (database/04_constraints.sql).
SELECT conname,pg_get_constraintdef(oid) AS definition FROM pg_constraint WHERE conrelid='public.grades'::regclass AND contype='c';
-- 6 бағасын енгізу тыйым салынған; жеке тест базасында тексеріңіз.
-- INSERT INTO grades(student_id,subject_id,teacher_id,grade) VALUES (1,1,1,6);
