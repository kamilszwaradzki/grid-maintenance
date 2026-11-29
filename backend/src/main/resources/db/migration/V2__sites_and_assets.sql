create table site
(
    id         uuid primary key,
    code       varchar(32)  not null,
    name       varchar(200) not null,
    type       varchar(32)  not null,
    voltage_kv integer      not null,
    address    varchar(300),
    created_at timestamptz  not null,
    updated_at timestamptz  not null,
    version    bigint       not null,
    constraint uq_site_code unique (code),
    constraint ck_site_type check (type in ('MAIN_SUBSTATION', 'SUBSTATION', 'SWITCHING_STATION')),
    constraint ck_site_voltage check (voltage_kv > 0)
);

create table asset
(
    id            uuid primary key,
    site_id    uuid         not null,
    serial_number varchar(64)  not null,
    name          varchar(200) not null,
    type          varchar(32)  not null,
    status        varchar(32)  not null,
    manufacturer  varchar(100),
    installed_on  date,
    created_at    timestamptz  not null,
    updated_at    timestamptz  not null,
    version       bigint       not null,
    constraint fk_asset_site foreign key (site_id) references site (id) on delete restrict,
    constraint uq_asset_serial_number unique (serial_number),
    constraint ck_asset_type check (type in ('TRANSFORMER', 'CIRCUIT_BREAKER', 'DISCONNECTOR', 'PROTECTION_RELAY', 'METER')),
    constraint ck_asset_status check (status in ('IN_SERVICE', 'OUT_OF_SERVICE', 'DECOMMISSIONED'))
);

-- Postgres does not index foreign keys automatically; assets are listed per site.
create index ix_asset_site_id on asset (site_id);
