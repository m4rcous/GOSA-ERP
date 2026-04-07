-- =============================================================================
-- V6__trabajadores_tipo.sql
-- Agrega tipo (FIJO | TEMPORAL), rol y fecha_ingreso a trabajadores.
-- Los trabajadores existentes se marcan como FIJO por defecto.
-- =============================================================================

ALTER TABLE trabajadores
    ADD COLUMN tipo          VARCHAR(10)  NOT NULL DEFAULT 'FIJO'
        CHECK (tipo IN ('FIJO', 'TEMPORAL')),
    ADD COLUMN rol           VARCHAR(100),
    ADD COLUMN fecha_ingreso DATE;

COMMENT ON COLUMN trabajadores.tipo IS
    'FIJO: trabaja mensualmente con rol definido. TEMPORAL: contratado para actividad puntual.';
COMMENT ON COLUMN trabajadores.rol IS
    'Rol del trabajador fijo. Ej: Cosechador, Regador, Empacador. NULL para temporales.';
COMMENT ON COLUMN trabajadores.fecha_ingreso IS
    'Fecha de ingreso al fundo. Aplica principalmente a trabajadores fijos.';