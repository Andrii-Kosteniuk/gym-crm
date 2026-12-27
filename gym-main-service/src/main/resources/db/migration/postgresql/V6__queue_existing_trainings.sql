INSERT INTO workload_outbox (trainer_username, transaction_id, payload)
SELECT u.username, gen_random_uuid()::text,
       json_build_object(
           'trainingId', t.id,
           'trainerUsername', u.username,
           'trainerFirstName', u.first_name,
           'trainerLastName', u.last_name,
           'active', u.active,
           'trainingDate', t.training_date,
           'trainingDuration', t.duration_minutes,
           'action', 'ADD'
       )::text
FROM trainings t
JOIN users u ON u.id = t.trainer_id
ORDER BY t.id;
