-- V004 aditiva: configuración y comunicados. Preserva las 40 tablas anteriores.
CREATE TABLE institucion (
 id TINYINT PRIMARY KEY, nombre VARCHAR(150) NOT NULL DEFAULT 'EduGestión Secundaria',
 codigo_modular VARCHAR(20) NULL, direccion VARCHAR(250) NULL, telefono VARCHAR(30) NULL,
 correo VARCHAR(254) NULL, director VARCHAR(150) NULL, id_anio_activo INT NULL,
 FOREIGN KEY(id_anio_activo) REFERENCES anios_escolares(id), CHECK(id=1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO institucion(id,nombre) VALUES(1,'EduGestión Secundaria');
CREATE TABLE comunicados (
 id INT PRIMARY KEY AUTO_INCREMENT, titulo VARCHAR(180) NOT NULL, contenido TEXT NOT NULL,
 fecha DATE NOT NULL, prioridad VARCHAR(12) NOT NULL, estado VARCHAR(12) NOT NULL DEFAULT 'BORRADOR',
 destino VARCHAR(15) NOT NULL, id_grado TINYINT NULL, id_seccion INT NULL, version INT NOT NULL DEFAULT 1,
 id_actor INT NOT NULL, actualizado TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(id_grado) REFERENCES grados(id), FOREIGN KEY(id_seccion) REFERENCES secciones(id), FOREIGN KEY(id_actor) REFERENCES usuarios(id),
 CHECK(prioridad IN ('NORMAL','IMPORTANTE','URGENTE')),CHECK(estado IN ('BORRADOR','PUBLICADO','ARCHIVADO')),
 CHECK(destino IN ('INSTITUCION','DOCENTES','ESTUDIANTES','GRADO','SECCION')),
 CHECK((destino='GRADO' AND id_grado IS NOT NULL AND id_seccion IS NULL) OR (destino='SECCION' AND id_seccion IS NOT NULL AND id_grado IS NULL) OR (destino IN ('INSTITUCION','DOCENTES','ESTUDIANTES') AND id_grado IS NULL AND id_seccion IS NULL)),
 INDEX ix_comunicados(estado,fecha,prioridad),CHECK(version>0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE comunicados_versiones (
 id_comunicado INT NOT NULL, version INT NOT NULL,
 titulo VARCHAR(180) NOT NULL, contenido TEXT NOT NULL, fecha DATE NOT NULL, prioridad VARCHAR(12) NOT NULL,
 estado VARCHAR(12) NOT NULL, destino VARCHAR(15) NOT NULL, id_grado TINYINT NULL, id_seccion INT NULL,
 id_actor INT NOT NULL, registrado TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 PRIMARY KEY(id_comunicado,version), FOREIGN KEY(id_comunicado) REFERENCES comunicados(id), FOREIGN KEY(id_actor) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE comunicados_lecturas (
 id_comunicado INT NOT NULL, version INT NOT NULL, id_usuario INT NOT NULL,
 fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), PRIMARY KEY(id_comunicado,version,id_usuario),
 FOREIGN KEY(id_comunicado,version) REFERENCES comunicados_versiones(id_comunicado,version), FOREIGN KEY(id_usuario) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
