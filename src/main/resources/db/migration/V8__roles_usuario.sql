 -- =============================================================================
-- V8__roles_usuario.sql
-- Agrega columna de rol a la tabla usuarios.
-- Todos los usuarios existentes quedan como OPERADOR por defecto.
-- El usuario admin inicial se promueve a ADMIN.
-- =============================================================================

ALTER TABLE usuarios
    ADD COLUMN rol VARCHAR(20) NOT NULL DEFAULT 'OPERADOR';

UPDATE usuarios
SET rol = 'ADMIN'
WHERE username = 'admin';
