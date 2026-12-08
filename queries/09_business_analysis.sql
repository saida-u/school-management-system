SELECT sub.name,COUNT(g.id) AS grade_count,ROUND(AVG(g.grade),2) AS avg_grade FROM subjects sub LEFT JOIN grades g ON g.subject_id=sub.id GROUP BY sub.id,sub.name ORDER BY sub.id;
SELECT student_id, AVG(grade) AS avg_grade, DENSE_RANK() OVER(ORDER BY AVG(grade) DESC) AS performance_rank FROM grades WHERE grade IS NOT NULL GROUP BY student_id ORDER BY performance_rank,student_id;
SELECT student_id FROM grades UNION SELECT student_id FROM attendance;
SELECT student_id FROM grades INTERSECT SELECT student_id FROM attendance;
SELECT id FROM students EXCEPT SELECT student_id FROM grades;
