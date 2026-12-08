SELECT s.id, s.full_name, c.name AS class_name FROM students s JOIN classes c ON c.id=s.class_id ORDER BY s.id LIMIT 10;
SELECT g.id, s.full_name, sub.name AS subject, t.full_name AS teacher, g.grade FROM grades g JOIN students s ON s.id=g.student_id JOIN subjects sub ON sub.id=g.subject_id JOIN teachers t ON t.id=g.teacher_id ORDER BY g.id LIMIT 10;
SELECT s.id, s.full_name, p.full_name AS parent FROM students s LEFT JOIN student_parents sp ON sp.student_id=s.id LEFT JOIN parents p ON p.id=sp.parent_id ORDER BY s.id LIMIT 10;
