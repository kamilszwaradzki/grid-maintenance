create table app_user
(
    id            uuid primary key,
    email         varchar(254) not null,
    full_name     varchar(200) not null,
    password_hash varchar(100) not null,
    role          varchar(16)  not null,
    enabled       boolean      not null,
    created_at    timestamptz  not null,
    updated_at    timestamptz  not null,
    version       bigint       not null,
    constraint uq_app_user_email unique (email),
    constraint ck_app_user_role check (role in ('TECHNICIAN', 'MANAGER', 'ADMIN'))
);

-- Nullable: incidents reported before user accounts existed have no known reporter.
alter table incident
    add column reported_by_id uuid references app_user (id),
    add column assignee_id    uuid references app_user (id);

create index ix_incident_assignee_id on incident (assignee_id);

create table incident_history
(
    id          uuid primary key,
    incident_id uuid        not null references incident (id),
    action      varchar(16) not null,
    from_status varchar(16),
    to_status   varchar(16) not null,
    actor_id    uuid references app_user (id),
    assignee_id uuid references app_user (id),
    comment     varchar(2000),
    occurred_at timestamptz not null,
    constraint ck_incident_history_action check (action in
        ('REPORTED', 'UPDATED', 'ASSIGNED', 'START', 'RESOLVE', 'REOPEN', 'CLOSE', 'REJECT'))
);

create index ix_incident_history_incident_id on incident_history (incident_id, occurred_at);

insert into incident_history (id, incident_id, action, from_status, to_status, occurred_at)
select gen_random_uuid(), id, 'REPORTED', null, 'OPEN', created_at
from incident;
