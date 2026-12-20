ALTER TABLE processed_trainings
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE trainer_workload_month
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;