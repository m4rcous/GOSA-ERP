-- =============================================================================
-- V4__detalle_ventas_variedad.sql
-- Agrega variedad_id (opcional) a detalle_ventas.
-- Null cuando la venta es Al Barre o no se especifica variedad.
-- =============================================================================

ALTER TABLE detalle_ventas
    ADD COLUMN variedad_id BIGINT REFERENCES variedades(id);

COMMENT ON COLUMN detalle_ventas.variedad_id IS
    'Variedad del producto vendido. NULL en ventas Al Barre o cuando no aplica.';