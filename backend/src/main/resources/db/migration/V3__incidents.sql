create table incident
(
    id          uuid primary key,
    asset_id    uuid         not null,
    title       varchar(200) not null,
    description varchar(4000),
    severity    varchar(16)  not null,
    status      varchar(16)  not null,
    occurred_at timestamptz  not null,
    resolved_at timestamptz,
    created_at  timestamptz  not null,
    updated_at  timestamptz  not null,
    version     bigint       not null,
    constraint fk_incident_asset foreign key (asset_id) references asset (id) on delete restrict,
    constraint ck_incident_severity check (severity in ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    constraint ck_incident_status check (status in ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')),
    constraint ck_incident_resolved_at check (resolved_at is null or status in ('RESOLVED', 'CLOSED'))
);

create index ix_incident_asset_id on incident (asset_id);
create index ix_incident_status_occurred_at on incident (status, occurred_at desc);
