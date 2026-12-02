-- Núcleo institucional V001. No contiene cuentas ni contraseñas predeterminadas.
-- Ejecutar únicamente mediante el inicializador local sobre una base nueva/vacía.
CREATE TABLE schema_migrations (
 version INT PRIMARY KEY, checksum CHAR(64) CHARACTER SET ascii NOT NULL,
 aplicada_en TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE roles (
 id INT PRIMARY KEY AUTO_INCREMENT,
 codigo VARCHAR(20) CHARACTER SET ascii COLLATE ascii_bin NOT NULL UNIQUE,
 CONSTRAINT ck_rol CHECK (codigo IN ('DIRECTOR','DOCENTE','ESTUDIANTE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO roles(codigo) VALUES ('DIRECTOR'),('DOCENTE'),('ESTUDIANTE');
CREATE TABLE personas (
 id INT PRIMARY KEY AUTO_INCREMENT,
 nombres VARCHAR(100) NOT NULL, apellidos VARCHAR(100) NOT NULL,
 tipo_documento VARCHAR(12) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
 numero_documento VARCHAR(30) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
 pais_emisor CHAR(2) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
 fecha_nacimiento DATE NULL, correo VARCHAR(254) NULL, telefono VARCHAR(25) NULL,
 direccion VARCHAR(255) NULL,
 creada_en TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 UNIQUE KEY uq_documento(tipo_documento,pais_emisor,numero_documento),
 CONSTRAINT ck_tipo_doc CHECK(tipo_documento IN ('DNI','CE','PASAPORTE')),
 CONSTRAINT ck_nombres CHECK(CHAR_LENGTH(TRIM(nombres))>0 AND CHAR_LENGTH(TRIM(apellidos))>0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE usuarios (
 id INT PRIMARY KEY AUTO_INCREMENT, id_persona INT NULL UNIQUE, id_rol INT NOT NULL,
 usuario VARCHAR(40) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL UNIQUE,
 credencial_hash VARCHAR(255) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
 debe_cambiar_clave BOOLEAN NOT NULL DEFAULT TRUE,
 activo BOOLEAN NOT NULL DEFAULT TRUE, auth_version INT NOT NULL DEFAULT 0,
 creado_en TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(id_persona) REFERENCES personas(id), FOREIGN KEY(id_rol) REFERENCES roles(id),
 CONSTRAINT ck_auth_version CHECK(auth_version>=0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE estudiantes (
 id INT PRIMARY KEY AUTO_INCREMENT, id_persona INT NOT NULL UNIQUE,
 id_usuario INT NOT NULL UNIQUE, codigo VARCHAR(30) CHARACTER SET ascii NOT NULL UNIQUE,
 FOREIGN KEY(id_persona) REFERENCES personas(id), FOREIGN KEY(id_usuario) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE docentes (
 id INT PRIMARY KEY AUTO_INCREMENT, id_persona INT NOT NULL UNIQUE,
 id_usuario INT NOT NULL UNIQUE, codigo VARCHAR(30) CHARACTER SET ascii NOT NULL UNIQUE,
 especialidad VARCHAR(150) NOT NULL,
 FOREIGN KEY(id_persona) REFERENCES personas(id), FOREIGN KEY(id_usuario) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE auditoria_eventos (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, id_actor INT NULL,
 fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), accion VARCHAR(50) NOT NULL,
 entidad VARCHAR(30) NOT NULL, entidad_id VARCHAR(64) NOT NULL,
 cambios JSON NOT NULL, motivo VARCHAR(500) NOT NULL,
 FOREIGN KEY(id_actor) REFERENCES usuarios(id),
 INDEX ix_audit_entidad(entidad,entidad_id,fecha), INDEX ix_audit_actor(id_actor,fecha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE auth_intentos (
 clave CHAR(64) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
 fallos INT NOT NULL DEFAULT 0, ventana TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 bloqueado_hasta TIMESTAMP NULL,
 CONSTRAINT ck_fallos CHECK(fallos>=0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
