-- Esquema PostgreSQL

drop table if exists movimiento;
drop table if exists cuenta;
drop table if exists cliente;
drop table if exists persona;

-- =========================
-- TABLA PERSONA (base)
-- =========================
create table persona (
    persona_id serial primary key,
    nombre varchar(100) not null,
    genero varchar(20),
    edad int,
    identificacion varchar(50) unique not null,
    direccion varchar(255),
    telefono varchar(20)
);

-- =========================
-- TABLA CLIENTE (hereda persona)
-- =========================
create table cliente (
    cliente_id int primary key,
    contrasena varchar(100) not null,
    estado boolean not null,

    constraint fk_cliente_persona
        foreign key (cliente_id)
        references persona(persona_id)
        on delete cascade
);

-- =========================
-- TABLA CUENTA
-- =========================
create table cuenta (
    numero_cuenta varchar(20) primary key,
    tipo_cuenta varchar(50) not null,
    saldo_inicial numeric(12,2) not null,
    estado boolean not null,

    cliente_id int not null,

    constraint fk_cuenta_cliente
        foreign key (cliente_id)
        references cliente(cliente_id)
);

-- =========================
-- TABLA MOVIMIENTO
-- =========================
create table movimiento (
    movimiento_id serial primary key,
    fecha timestamp not null default current_timestamp,
    tipo_movimiento varchar(50),
    valor numeric(12,2) not null,
    saldo numeric(12,2) not null,

    numero_cuenta varchar(20) not null,

    constraint fk_movimiento_cuenta
        foreign key (numero_cuenta)
        references cuenta(numero_cuenta)
);

