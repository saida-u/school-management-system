SELECT conname,pg_get_constraintdef(oid) AS definition FROM pg_constraint WHERE conrelid='public.attendance'::regclass AND contype='c';
SELECT status,COUNT(*) FROM attendance GROUP BY status;
