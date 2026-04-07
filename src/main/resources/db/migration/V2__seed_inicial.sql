-- =============================================================================
-- V2__seed_inicial.sql
-- Datos iniciales necesarios para que el sistema arranque.
-- =============================================================================

INSERT INTO usuarios (username, password_hash, activo)
VALUES ('admin', '$2a$12$nNX7PQWOGqQN22rSA1wqNuy3qu4r5C2cnzSxVcRmIIdfqbCXG.tZy', TRUE);

INSERT INTO configuracion_notificaciones (email_destino, whatsapp_numero)
VALUES (NULL, NULL);

INSERT INTO productos (nombre, unidad_medida, activo) VALUES
                                                          ('Maracuyá',  'kg', TRUE),
                                                          ('Frambuesa', 'kg', TRUE),
                                                          ('Palta',     'kg', TRUE);