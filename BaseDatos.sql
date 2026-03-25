-- ============================================================
-- SCRIPT BASE DE DATOS - DEVSU  TEST
-- Autor: Paula Ruiz
-- Descripción: Script de creación y datos iniciales
-- ============================================================

-- ============================================================
-- BASE DE DATOS: clientes_db (ms-clientes)
-- ============================================================

-- Secuencia para Persona (TABLE_PER_CLASS)
CREATE SEQUENCE IF NOT EXISTS persona_seq
    START WITH 1
    INCREMENT BY 1;

-- Tabla Clientes (hereda de Persona con TABLE_PER_CLASS)
CREATE TABLE IF NOT EXISTS clientes (
    id              BIGINT PRIMARY KEY DEFAULT nextval('persona_seq'),
    nombre          VARCHAR(255) NOT NULL,
    genero          VARCHAR(50),
    edad            INTEGER,
    identificacion  VARCHAR(100) NOT NULL UNIQUE,
    direccion       VARCHAR(255),
    telefono        VARCHAR(20),
    cliente_id      VARCHAR(100) NOT NULL UNIQUE,
    contrasena      VARCHAR(255) NOT NULL,
    estado          BOOLEAN NOT NULL DEFAULT TRUE
);

-- Datos de prueba - Clientes
INSERT INTO clientes (nombre, genero, edad, identificacion, direccion, telefono, cliente_id, contrasena, estado)
VALUES
    ('Jose Lema',           'Masculino', 30, '1234567890', 'Otavalo sn y principal',    '098254785', 'JoseLema',          '1234', TRUE),
    ('Marianela Montalvo',  'Femenino',  25, '0987654321', 'Amazonas y NNUU',           '097548965', 'MarianelaMontalvo', '5678', TRUE),
    ('Juan Osorio',         'Masculino', 35, '1122334455', '13 de junio y equinoccial', '098874587', 'JuanOsorio',        '1245', TRUE);

-- ============================================================
-- BASE DE DATOS: cuentas_db (ms-cuentas)
-- ============================================================

-- Tabla Cuentas
CREATE TABLE IF NOT EXISTS cuentas (
    id              BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    numero_cuenta   VARCHAR(20)    NOT NULL UNIQUE,
    tipo_cuenta     VARCHAR(50)    NOT NULL,
    saldo_inicial   NUMERIC(15,2)  NOT NULL,
    estado          BOOLEAN        NOT NULL DEFAULT TRUE,
    cliente_id      VARCHAR(100)   NOT NULL
);

-- Tabla Movimientos
CREATE TABLE IF NOT EXISTS movimientos (
    id               BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    fecha            DATE           NOT NULL,
    tipo_movimiento  VARCHAR(50)    NOT NULL,
    valor            NUMERIC(15,2)  NOT NULL,
    saldo            NUMERIC(15,2)  NOT NULL,
    cuenta_id        BIGINT         NOT NULL REFERENCES cuentas(id)
);

-- Datos de prueba - Cuentas
INSERT INTO cuentas (numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id)
VALUES
    ('478758', 'Ahorros',   2000.00, TRUE, 'JoseLema'),
    ('225487', 'Corriente', 100.00,  TRUE, 'MarianelaMontalvo'),
    ('495878', 'Ahorros',   0.00,    TRUE, 'JuanOsorio'),
    ('496825', 'Ahorros',   540.00,  TRUE, 'MarianelaMontalvo');

-- Datos de prueba - Movimientos
INSERT INTO movimientos (fecha, tipo_movimiento, valor, saldo, cuenta_id)
VALUES
    ('2022-02-10', 'Retiro',   -575.00, 1425.00, (SELECT id FROM cuentas WHERE numero_cuenta = '478758')),
    ('2022-02-10', 'Deposito',  600.00,  700.00, (SELECT id FROM cuentas WHERE numero_cuenta = '225487')),
    ('2022-02-08', 'Retiro',   -540.00,    0.00, (SELECT id FROM cuentas WHERE numero_cuenta = '496825'));