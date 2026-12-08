SELECT c.name AS class_name,COUNT(h.id) AS homework_count FROM classes c LEFT JOIN homework h ON h.class_id=c.id GROUP BY c.id,c.name ORDER BY c.id;
