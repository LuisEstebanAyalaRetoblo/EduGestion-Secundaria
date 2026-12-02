-- V002: aditiva. Aplicar únicamente tras respaldo verificado; no modifica V001.
CREATE TABLE anios_escolares (
 id INT PRIMARY KEY AUTO_INCREMENT, anio SMALLINT NOT NULL UNIQUE,
 inicio DATE NOT NULL, fin DATE NOT NULL,
 estado VARCHAR(15) NOT NULL DEFAULT 'ABIERTO',
 CHECK(anio BETWEEN 2000 AND 2200), CHECK(inicio<=fin),
 CHECK(estado IN ('PLANIFICADO','ABIERTO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE trimestres (
 id INT PRIMARY KEY AUTO_INCREMENT, id_anio INT NOT NULL, numero TINYINT NOT NULL,
 inicio DATE NOT NULL, fin DATE NOT NULL,
 UNIQUE(id_anio,numero), FOREIGN KEY(id_anio) REFERENCES anios_escolares(id),
 CHECK(numero BETWEEN 1 AND 3), CHECK(inicio<=fin)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE grados (
 id TINYINT PRIMARY KEY, nombre VARCHAR(30) NOT NULL UNIQUE,
 activo BOOLEAN NOT NULL DEFAULT TRUE, CHECK(id BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO grados(id,nombre) VALUES (1,'Primero'),(2,'Segundo'),(3,'Tercero'),(4,'Cuarto'),(5,'Quinto');
CREATE TABLE aulas (
 id INT PRIMARY KEY AUTO_INCREMENT, codigo VARCHAR(20) NOT NULL UNIQUE,
 nombre VARCHAR(80) NOT NULL, capacidad SMALLINT NOT NULL,
 activo BOOLEAN NOT NULL DEFAULT TRUE, CHECK(capacidad BETWEEN 1 AND 200)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE secciones (
 id INT PRIMARY KEY AUTO_INCREMENT, id_anio INT NOT NULL, id_grado TINYINT NOT NULL,
 id_aula INT NOT NULL, nombre VARCHAR(10) NOT NULL, capacidad SMALLINT NOT NULL,
 activo BOOLEAN NOT NULL DEFAULT TRUE,
 UNIQUE(id_anio,id_grado,nombre), UNIQUE(id,id_anio),
 FOREIGN KEY(id_anio) REFERENCES anios_escolares(id), FOREIGN KEY(id_grado) REFERENCES grados(id),
 FOREIGN KEY(id_aula) REFERENCES aulas(id), CHECK(capacidad BETWEEN 1 AND 200)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE cursos (
 id INT PRIMARY KEY AUTO_INCREMENT, codigo VARCHAR(20) NOT NULL UNIQUE,
 nombre VARCHAR(100) NOT NULL, horas_semanales DECIMAL(4,1) NOT NULL,
 activo BOOLEAN NOT NULL DEFAULT TRUE, CHECK(horas_semanales>0 AND horas_semanales<=40)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE ofertas_academicas (
 id INT PRIMARY KEY AUTO_INCREMENT, id_seccion INT NOT NULL, id_curso INT NOT NULL,
 horas_semanales DECIMAL(4,1) NOT NULL, activo BOOLEAN NOT NULL DEFAULT TRUE,
 UNIQUE(id_seccion,id_curso), FOREIGN KEY(id_seccion) REFERENCES secciones(id),
 FOREIGN KEY(id_curso) REFERENCES cursos(id), CHECK(horas_semanales>0 AND horas_semanales<=40)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE apoderados (
 id INT PRIMARY KEY AUTO_INCREMENT, id_persona INT NOT NULL UNIQUE,
 FOREIGN KEY(id_persona) REFERENCES personas(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE estudiante_apoderado (
 id_estudiante INT NOT NULL, id_apoderado INT NOT NULL, parentesco VARCHAR(40) NOT NULL,
 activo BOOLEAN NOT NULL DEFAULT TRUE, PRIMARY KEY(id_estudiante,id_apoderado),
 FOREIGN KEY(id_estudiante) REFERENCES estudiantes(id), FOREIGN KEY(id_apoderado) REFERENCES apoderados(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE matriculas (
 id INT PRIMARY KEY AUTO_INCREMENT, id_estudiante INT NOT NULL, id_anio INT NOT NULL,
 id_apoderado_principal INT NOT NULL, fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 estado VARCHAR(15) NOT NULL DEFAULT 'ACTIVA', motivo_estado VARCHAR(500) NULL,
 UNIQUE(id_estudiante,id_anio), UNIQUE(id,id_anio),
 FOREIGN KEY(id_estudiante) REFERENCES estudiantes(id), FOREIGN KEY(id_anio) REFERENCES anios_escolares(id),
 FOREIGN KEY(id_estudiante,id_apoderado_principal) REFERENCES estudiante_apoderado(id_estudiante,id_apoderado),
 CHECK(estado IN ('ACTIVA','RETIRADA'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE autorizaciones_cupo (
 id INT PRIMARY KEY AUTO_INCREMENT, id_estudiante INT NOT NULL, id_seccion INT NOT NULL,
 id_director INT NOT NULL, motivo VARCHAR(500) NOT NULL,
 fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(id_estudiante) REFERENCES estudiantes(id), FOREIGN KEY(id_seccion) REFERENCES secciones(id),
 FOREIGN KEY(id_director) REFERENCES usuarios(id), CHECK(CHAR_LENGTH(TRIM(motivo))>=10)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE historial_secciones (
 id INT PRIMARY KEY AUTO_INCREMENT, id_matricula INT NOT NULL, id_anio INT NOT NULL,
 id_seccion INT NOT NULL, inicio TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), fin TIMESTAMP(6) NULL,
 motivo VARCHAR(500) NOT NULL, id_actor INT NOT NULL, id_autorizacion_cupo INT NULL,
 matricula_vigente INT GENERATED ALWAYS AS (IF(fin IS NULL,id_matricula,NULL)) STORED UNIQUE,
 FOREIGN KEY(id_matricula,id_anio) REFERENCES matriculas(id,id_anio),
 FOREIGN KEY(id_seccion,id_anio) REFERENCES secciones(id,id_anio),
 FOREIGN KEY(id_actor) REFERENCES usuarios(id), FOREIGN KEY(id_autorizacion_cupo) REFERENCES autorizaciones_cupo(id),
 INDEX ix_ocupacion(id_seccion,fin,id_matricula), CHECK(fin IS NULL OR fin>=inicio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE asignaciones_docentes (
 id INT PRIMARY KEY AUTO_INCREMENT, id_oferta INT NOT NULL, id_docente INT NOT NULL,
 inicio TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), fin TIMESTAMP(6) NULL,
 motivo VARCHAR(500) NOT NULL,
 oferta_vigente INT GENERATED ALWAYS AS (IF(fin IS NULL,id_oferta,NULL)) STORED UNIQUE,
 FOREIGN KEY(id_oferta) REFERENCES ofertas_academicas(id), FOREIGN KEY(id_docente) REFERENCES docentes(id),
 INDEX ix_carga(id_docente,fin), CHECK(fin IS NULL OR fin>=inicio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE tutorias (
 id INT PRIMARY KEY AUTO_INCREMENT, id_seccion INT NOT NULL, id_docente INT NOT NULL,
 inicio TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), fin TIMESTAMP(6) NULL,
 motivo VARCHAR(500) NOT NULL,
 seccion_vigente INT GENERATED ALWAYS AS (IF(fin IS NULL,id_seccion,NULL)) STORED UNIQUE,
 FOREIGN KEY(id_seccion) REFERENCES secciones(id), FOREIGN KEY(id_docente) REFERENCES docentes(id),
 INDEX ix_tutor(id_docente,fin), CHECK(fin IS NULL OR fin>=inicio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
