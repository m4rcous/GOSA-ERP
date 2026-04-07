-- =============================================================================
-- V1__init_schema.sql
-- Esquema inicial del ERP GOSA
-- =============================================================================

CREATE TABLE productos (
    id            BIGSERIAL PRIMARY KEY,
    nombre        VARCHAR(100) NOT NULL,
    unidad_medida VARCHAR(20)  NOT NULL,
    activo        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX uq_productos_nombre_lower ON productos (LOWER(nombre));

CREATE TABLE ventas (
    id            BIGSERIAL     PRIMARY KEY,
    fecha         DATE          NOT NULL,
    producto_id   BIGINT        NOT NULL REFERENCES productos(id),
    cantidad_kg   NUMERIC(10,3) NOT NULL CHECK (cantidad_kg > 0),
    precio_kg     NUMERIC(10,2) NOT NULL CHECK (precio_kg > 0),
    tipo_venta    VARCHAR(20)   NOT NULL CHECK (tipo_venta IN ('MAYORISTA', 'MINORISTA')),
    mercado       VARCHAR(150),
    cliente       VARCHAR(150),
    observaciones TEXT,
    total         NUMERIC(12,2) NOT NULL CHECK (total > 0),
    created_at    TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ventas_fecha        ON ventas (fecha DESC);
CREATE INDEX idx_ventas_producto_id  ON ventas (producto_id);

CREATE TABLE compras_insumos (
    id              BIGSERIAL     PRIMARY KEY,
    fecha           DATE          NOT NULL,
    tipo_insumo     VARCHAR(30)   NOT NULL CHECK (tipo_insumo IN ('FERTILIZANTE', 'HERRAMIENTA', 'GASOLINA', 'OTRO')),
    descripcion     VARCHAR(255)  NOT NULL,
    cantidad        NUMERIC(10,3) NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(10,2) NOT NULL CHECK (precio_unitario > 0),
    proveedor       VARCHAR(150),
    total           NUMERIC(12,2) NOT NULL CHECK (total > 0),
    created_at      TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_compras_fecha ON compras_insumos (fecha DESC);

CREATE TABLE maquinaria (
    id                BIGSERIAL    PRIMARY KEY,
    nombre            VARCHAR(100) NOT NULL,
    tipo              VARCHAR(100) NOT NULL,
    estado            VARCHAR(30)  NOT NULL CHECK (estado IN ('OPERATIVO', 'EN_MANTENIMIENTO', 'FUERA_DE_SERVICIO')),
    fecha_adquisicion DATE,
    created_at        TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE mantenimientos (
    id            BIGSERIAL     PRIMARY KEY,
    fecha         DATE          NOT NULL,
    maquinaria_id BIGINT        NOT NULL REFERENCES maquinaria(id),
    descripcion   VARCHAR(255)  NOT NULL,
    costo         NUMERIC(12,2) NOT NULL CHECK (costo > 0),
    created_at    TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_mantenimientos_maquinaria_fecha ON mantenimientos (maquinaria_id, fecha DESC);

CREATE TABLE trabajadores (
    id         BIGSERIAL    PRIMARY KEY,
    nombre     VARCHAR(150) NOT NULL,
    telefono   VARCHAR(20),
    activo     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE pagos (
    id               BIGSERIAL     PRIMARY KEY,
    trabajador_id    BIGINT        NOT NULL REFERENCES trabajadores(id),
    fecha            DATE          NOT NULL,
    actividad        VARCHAR(255)  NOT NULL,
    monto            NUMERIC(12,2) NOT NULL CHECK (monto > 0),
    horas_trabajadas NUMERIC(5,2),
    metodo_pago      VARCHAR(20)   NOT NULL CHECK (metodo_pago IN ('EFECTIVO', 'TRANSFERENCIA')),
    created_at       TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_pagos_fecha           ON pagos (fecha DESC);
CREATE INDEX idx_pagos_trabajador_id   ON pagos (trabajador_id);

CREATE TABLE usuarios (
    id              BIGSERIAL    PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    bloqueado_hasta TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE login_attempts (
    id         BIGSERIAL   PRIMARY KEY,
    username   VARCHAR(50) NOT NULL,
    fecha_hora TIMESTAMP   NOT NULL DEFAULT NOW(),
    exitoso    BOOLEAN     NOT NULL
);

CREATE INDEX idx_login_attempts_username_fecha ON login_attempts (username, fecha_hora DESC);

CREATE TABLE configuracion_notificaciones (
    id               BIGSERIAL    PRIMARY KEY,
    email_destino    VARCHAR(150),
    whatsapp_numero  VARCHAR(20),
    created_at       TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE log_notificaciones (
    id          BIGSERIAL    PRIMARY KEY,
    tipo        VARCHAR(20)  NOT NULL CHECK (tipo IN ('EMAIL', 'WHATSAPP')),
    estado      VARCHAR(20)  NOT NULL CHECK (estado IN ('ENVIADO', 'FALLIDO', 'REINTENTANDO')),
    intento     INTEGER      NOT NULL DEFAULT 1,
    mensaje     TEXT,
    fecha_hora  TIMESTAMP    NOT NULL DEFAULT NOW()
);