SELECT grade, COUNT(*) AS grade_count FROM grades GROUP BY grade ORDER BY grade;
SELECT c.name, COUNT(s.id) AS student_count FROM classes c LEFT JOIN students s ON s.class_id=c.id GROUP BY c.id,c.name HAVING COUNT(s.id)>0 ORDER BY c.id;
