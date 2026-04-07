-- =============================================================================
-- V5__ventas_producto.sql
-- Agrega producto_id a ventas para identificar explícitamente qué producto
-- se vendió en la cabecera, sin inferirlo desde los detalles.
-- =============================================================================

ALTER TABLE ventas
    ADD COLUMN producto_id BIGINT NOT NULL REFERENCES productos(id);

COMMENT ON COLUMN ventas.producto_id IS
    'Producto principal de la venta. Todas las categorías y variedades de los detalles deben pertenecer a este producto.';

ALTER TABLE ventas
DROP CONSTRAINT IF EXISTS ventas_tipo_venta_check;

ALTER TABLE ventas
    ADD CONSTRAINT ventas_tipo_venta_check
        CHECK (tipo_venta IN ('POR_CATEGORIA', 'AL_BARRE'));

CREATE INDEX idx_ventas_producto_id ON ventas (producto_id);