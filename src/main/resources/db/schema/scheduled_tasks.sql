-- db-scheduler scheduled_tasks table schema for PostgreSQL
-- This table stores all scheduled task executions

CREATE TABLE IF NOT EXISTS scheduled_tasks (
    task_name text NOT NULL,
    task_instance text NOT NULL,
    task_data bytea NULL,
    execution_time timestamptz NOT NULL,
    picked bool NOT NULL,
    picked_by text NULL,
    last_success timestamptz NULL,
    last_failure timestamptz NULL,
    consecutive_failures int4 NULL,
    last_heartbeat timestamptz NULL,
    "version" int8 NOT NULL,
    CONSTRAINT scheduled_tasks_pkey PRIMARY KEY (task_name, task_instance)
);

-- Indexes for better query performance
CREATE INDEX IF NOT EXISTS execution_time_idx ON scheduled_tasks USING btree (execution_time);
CREATE INDEX IF NOT EXISTS last_heartbeat_idx ON scheduled_tasks USING btree (last_heartbeat);
