-- V006: amplía rol administrativo; no cambia cuentas ni credenciales existentes.
ALTER TABLE roles DROP CHECK ck_rol;
ALTER TABLE roles ADD CONSTRAINT ck_rol CHECK(codigo IN ('IT','DIRECTOR','DOCENTE','ESTUDIANTE'));
INSERT INTO roles(codigo) VALUES('IT');
