-- Aplicar una vez a una base SGPE existente que todavía no tiene IDIOMA.
ALTER TABLE sgpe.FIDE_USUARIO_TB
    ADD COLUMN IDIOMA VARCHAR(2),
    ADD CONSTRAINT CK_USUARIO_IDIOMA CHECK (IDIOMA IN ('es', 'en'));
