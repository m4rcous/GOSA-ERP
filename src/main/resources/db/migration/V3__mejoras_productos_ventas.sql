-- =============================================================================
-- V3__mejoras_productos_ventas.sql
-- Rediseño de productos (variedades + categorías) y ventas (Venta + DetalleVenta)
-- =============================================================================

ALTER TABLE productos DROP COLUMN unidad_medida;

CREATE TABLE variedades (
    id          BIGSERIAL    PRIMARY KEY,
    producto_id BIGINT       NOT NULL REFERENCES productos(id),
    nombre      VARCHAR(100) NOT NULL,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX uq_variedades_producto_nombre
    ON variedades (producto_id, LOWER(nombre));

CREATE TABLE categorias_producto (
    id          BIGSERIAL    PRIMARY KEY,
    producto_id BIGINT       NOT NULL REFERENCES productos(id),
    nombre      VARCHAR(100) NOT NULL,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX uq_categorias_producto_nombre
    ON categorias_producto (producto_id, LOWER(nombre));

DROP INDEX IF EXISTS idx_ventas_fecha;
DROP INDEX IF EXISTS idx_ventas_producto_id;
DROP TABLE IF EXISTS ventas;

CREATE TABLE ventas (
    id              BIGSERIAL     PRIMARY KEY,
    fecha           DATE          NOT NULL,
    tipo_venta      VARCHAR(20)   NOT NULL CHECK (tipo_venta IN ('POR_VARIEDAD', 'AL_BARRE')),
    numero_pesadas  INTEGER       NOT NULL DEFAULT 0,
    precio_total    NUMERIC(12,2) NOT NULL DEFAULT 0,
    observaciones   TEXT,
    created_at      TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ventas_fecha ON ventas (fecha DESC);

CREATE TABLE detalle_ventas (
    id               BIGSERIAL     PRIMARY KEY,
    venta_id         BIGINT        NOT NULL REFERENCES ventas(id),
    categoria_id     BIGINT        NOT NULL REFERENCES categorias_producto(id),
    comercializacion VARCHAR(20)   NOT NULL CHECK (comercializacion IN ('MAYORISTA', 'MINORISTA')),
    kg               NUMERIC(10,3) NOT NULL CHECK (kg > 0),
    precio_kg        NUMERIC(10,2) NOT NULL CHECK (precio_kg > 0),
    subtotal         NUMERIC(12,2) NOT NULL CHECK (subtotal > 0),
    created_at       TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_detalle_ventas_venta_id      ON detalle_ventas (venta_id);
CREATE INDEX idx_detalle_ventas_categoria_id  ON detalle_ventas (categoria_id);

INSERT INTO categorias_producto (producto_id, nombre) VALUES
                                                          (1, 'Primera'),
                                                          (1, 'Segunda'),
                                                          (1, 'Pasa'),
                                                          (1, 'Barre');

INSERT INTO categorias_producto (producto_id, nombre) VALUES
                                                          (2, 'Barre');
