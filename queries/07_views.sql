CREATE OR REPLACE VIEW v_student_performance AS SELECT s.id AS student_id,s.full_name,c.name AS class_name,COUNT(g.id) AS grade_count,ROUND(AVG(g.grade),2) AS avg_grade FROM students s LEFT JOIN classes c ON c.id=s.class_id LEFT JOIN grades g ON g.student_id=s.id GROUP BY s.id,s.full_name,c.name;
SELECT * FROM v_student_performance ORDER BY student_id LIMIT 10;
