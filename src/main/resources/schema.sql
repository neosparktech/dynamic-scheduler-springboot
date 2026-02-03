-- H2 Database Schema for db-scheduler (default profile)
-- This file is automatically executed by Spring Boot for H2 in-memory database

CREATE TABLE IF NOT EXISTS scheduled_tasks (
    task_name VARCHAR(100) NOT NULL,
    task_instance VARCHAR(100) NOT NULL,
    task_data BLOB NULL,
    execution_time TIMESTAMP WITH TIME ZONE NOT NULL,
    picked BOOLEAN NOT NULL,
    picked_by VARCHAR(50) NULL,
    last_success TIMESTAMP WITH TIME ZONE NULL,
    last_failure TIMESTAMP WITH TIME ZONE NULL,
    consecutive_failures INT NULL,
    last_heartbeat TIMESTAMP WITH TIME ZONE NULL,
    version BIGINT NOT NULL,
    PRIMARY KEY (task_name, task_instance)
);

CREATE INDEX IF NOT EXISTS execution_time_idx ON scheduled_tasks (execution_time);
CREATE INDEX IF NOT EXISTS last_heartbeat_idx ON scheduled_tasks (last_heartbeat);
