-- =============================================================================
-- V7__presentaciones.sql
-- Agrega tabla presentaciones (ej: Clanche 300gr, Clanche 100gr) y actualiza
-- detalle_ventas para soportar ventas a granel (kg) y por presentación (unidades).
-- =============================================================================

CREATE TABLE presentaciones (
    id          BIGSERIAL    PRIMARY KEY,
    producto_id BIGINT       NOT NULL REFERENCES productos(id),
    nombre      VARCHAR(100) NOT NULL,
    gramaje     INTEGER,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX uq_presentaciones_producto_nombre
    ON presentaciones (producto_id, LOWER(nombre));

COMMENT ON COLUMN presentaciones.gramaje IS
    'Peso del envase en gramos. Útil para convertir unidades a kg en reportes.';

ALTER TABLE detalle_ventas
    ALTER COLUMN kg DROP NOT NULL;

ALTER TABLE detalle_ventas
    ADD COLUMN presentacion_id BIGINT REFERENCES presentaciones(id),
    ADD COLUMN cantidad        NUMERIC(10,3);

ALTER TABLE detalle_ventas
    ADD CONSTRAINT chk_detalle_ventas_cantidad
        CHECK (
            (presentacion_id IS NULL AND kg IS NOT NULL) OR
            (presentacion_id IS NOT NULL AND cantidad IS NOT NULL)
            );

COMMENT ON COLUMN detalle_ventas.presentacion_id IS
    'NULL = venta a granel en kg. NOT NULL = venta por presentación (unidades).';
COMMENT ON COLUMN detalle_ventas.cantidad IS
    'Cantidad en unidades cuando hay presentación. NULL cuando es a granel.';
COMMENT ON COLUMN detalle_ventas.kg IS
    'Kilogramos vendidos. NULL cuando hay presentación, NOT NULL cuando es a granel.';

CREATE INDEX idx_detalle_ventas_presentacion_id ON detalle_ventas (presentacion_id);