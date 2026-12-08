SELECT id, student_id, grade FROM grades WHERE grade > (SELECT AVG(grade) FROM grades) ORDER BY id;
SELECT id,full_name FROM students s WHERE NOT EXISTS (SELECT 1 FROM grades g WHERE g.student_id=s.id) ORDER BY id;
