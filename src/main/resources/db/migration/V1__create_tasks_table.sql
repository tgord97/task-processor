create table tasks (
    id bigserial primary key,
    name varchar(255) not null,
    duration_ms bigint not null check (duration_ms > 0),
    status varchar(32) not null,
    progress integer not null default 0 check (progress >= 0 and progress <= 100),
    result varchar(2000),
    retry_count integer not null default 0 check (retry_count >= 0),
    created_at timestamp with time zone not null,
    started_at timestamp with time zone,
    finished_at timestamp with time zone,
    execution_token varchar(36),
    updated_at timestamp with time zone not null,
    version bigint not null default 0
);

create index idx_tasks_status_id on tasks (status, id);
create index idx_tasks_in_progress_started_at on tasks (started_at) where status = 'IN_PROGRESS';
