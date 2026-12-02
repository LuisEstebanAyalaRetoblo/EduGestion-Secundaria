-- V003 aditiva: operaciones académicas. No modifica credenciales ni datos de V001/V002.
CREATE TABLE rubricas (
 id INT PRIMARY KEY AUTO_INCREMENT, tareas DECIMAL(5,2) NOT NULL,
 practicas DECIMAL(5,2) NOT NULL, examenes DECIMAL(5,2) NOT NULL,
 fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), id_actor INT NULL,
 FOREIGN KEY(id_actor) REFERENCES usuarios(id),
 CHECK(tareas>=0 AND practicas>=0 AND examenes>=0 AND tareas+practicas+examenes=100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO rubricas(tareas,practicas,examenes) VALUES(30,30,40);
CREATE TABLE politicas_recuperacion (
 id INT PRIMARY KEY AUTO_INCREMENT, modalidad CHAR(1) NOT NULL,
 id_actor INT NOT NULL, fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(id_actor) REFERENCES usuarios(id), CHECK(modalidad IN ('A','B','C'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE configuracion_operativa (
 id TINYINT PRIMARY KEY, id_rubrica INT NOT NULL, id_politica INT NULL,
 FOREIGN KEY(id_rubrica) REFERENCES rubricas(id), FOREIGN KEY(id_politica) REFERENCES politicas_recuperacion(id), CHECK(id=1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO configuracion_operativa(id,id_rubrica) SELECT 1,MIN(id) FROM rubricas;
CREATE TABLE horarios_clase (
 id INT PRIMARY KEY AUTO_INCREMENT, id_asignacion INT NOT NULL, id_aula INT NOT NULL,
 dia TINYINT NOT NULL, inicio TIME NOT NULL, fin TIME NOT NULL,
 activo BOOLEAN NOT NULL DEFAULT TRUE,
 FOREIGN KEY(id_asignacion) REFERENCES asignaciones_docentes(id), FOREIGN KEY(id_aula) REFERENCES aulas(id),
 CHECK(dia BETWEEN 1 AND 7), CHECK(inicio<fin), INDEX ix_horario(dia,activo,inicio,fin),INDEX ix_aula_hora(id_aula,dia,activo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE actas (
 id INT PRIMARY KEY AUTO_INCREMENT, id_oferta INT NOT NULL, id_trimestre INT NOT NULL,
 id_rubrica INT NOT NULL, estado VARCHAR(15) NOT NULL DEFAULT 'ABIERTO',
 UNIQUE(id_oferta,id_trimestre), FOREIGN KEY(id_oferta) REFERENCES ofertas_academicas(id),
 FOREIGN KEY(id_trimestre) REFERENCES trimestres(id), FOREIGN KEY(id_rubrica) REFERENCES rubricas(id),
 CHECK(estado IN ('ABIERTO','SOLICITADO','CERRADO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE evaluaciones_academicas (
 id INT PRIMARY KEY AUTO_INCREMENT, id_acta INT NOT NULL,
 categoria VARCHAR(12) NOT NULL, titulo VARCHAR(150) NOT NULL, descripcion VARCHAR(1000) NOT NULL,
 fecha DATE NOT NULL, FOREIGN KEY(id_acta) REFERENCES actas(id),
 CHECK(categoria IN ('TAREAS','PRACTICAS','EXAMENES')),INDEX ix_evaluaciones(id_acta,categoria,fecha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE notas_academicas (
 id INT PRIMARY KEY AUTO_INCREMENT, id_evaluacion INT NOT NULL, id_matricula INT NOT NULL,
 nota DECIMAL(4,2) NULL, publicada BOOLEAN NOT NULL DEFAULT FALSE,
 UNIQUE(id_evaluacion,id_matricula), FOREIGN KEY(id_evaluacion) REFERENCES evaluaciones_academicas(id),
 FOREIGN KEY(id_matricula) REFERENCES matriculas(id), CHECK(nota IS NULL OR nota BETWEEN 0 AND 20), CHECK(publicada=0 OR nota IS NOT NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE notas_historial (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, id_nota INT NOT NULL, anterior DECIMAL(4,2) NULL,
 nueva DECIMAL(4,2) NULL, publicada_anterior BOOLEAN NOT NULL, publicada_nueva BOOLEAN NOT NULL,
 id_actor INT NOT NULL, motivo VARCHAR(500) NOT NULL, fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(id_nota) REFERENCES notas_academicas(id), FOREIGN KEY(id_actor) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE solicitudes_academicas (
 id INT PRIMARY KEY AUTO_INCREMENT, tipo VARCHAR(12) NOT NULL, id_acta INT NOT NULL,
 id_nota INT NULL, anterior DECIMAL(4,2) NULL, propuesta DECIMAL(4,2) NULL,
 motivo VARCHAR(500) NOT NULL, estado VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE',
 id_solicitante INT NOT NULL, id_resolutor INT NULL, resolucion VARCHAR(500) NULL,
 fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), resuelta_en TIMESTAMP(6) NULL,
 cierre_pendiente INT GENERATED ALWAYS AS (IF(tipo='CIERRE' AND estado='PENDIENTE',id_acta,NULL)) STORED UNIQUE,
 nota_pendiente INT GENERATED ALWAYS AS (IF(tipo='CORRECCION' AND estado='PENDIENTE',id_nota,NULL)) STORED UNIQUE,
 FOREIGN KEY(id_acta) REFERENCES actas(id), FOREIGN KEY(id_nota) REFERENCES notas_academicas(id),
 FOREIGN KEY(id_solicitante) REFERENCES usuarios(id), FOREIGN KEY(id_resolutor) REFERENCES usuarios(id),
 CHECK(tipo IN ('CIERRE','CORRECCION')),CHECK(estado IN ('PENDIENTE','APROBADA','RECHAZADA','RETIRADA')),
 CHECK(tipo='CIERRE' OR (id_nota IS NOT NULL AND anterior BETWEEN 0 AND 20 AND propuesta BETWEEN 0 AND 20))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE resultados_trimestrales (
 id INT PRIMARY KEY AUTO_INCREMENT, id_acta INT NOT NULL, id_matricula INT NOT NULL,
 promedio_calculado DECIMAL(24,16) NOT NULL, promedio_visible DECIMAL(4,2) NOT NULL, oficial TINYINT NOT NULL,
 revision INT NOT NULL DEFAULT 1, UNIQUE(id_acta,id_matricula),
 FOREIGN KEY(id_acta) REFERENCES actas(id), FOREIGN KEY(id_matricula) REFERENCES matriculas(id),
 CHECK(oficial BETWEEN 0 AND 20)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE resultados_historial (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, id_resultado INT NOT NULL, calculado DECIMAL(24,16) NOT NULL,
 visible DECIMAL(4,2) NOT NULL, oficial TINYINT NOT NULL, id_actor INT NOT NULL,
 motivo VARCHAR(500) NOT NULL, fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(id_resultado) REFERENCES resultados_trimestrales(id), FOREIGN KEY(id_actor) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE resultados_anuales (
 id INT PRIMARY KEY AUTO_INCREMENT, id_matricula INT NOT NULL, id_curso INT NOT NULL,
 promedio DECIMAL(4,2) NOT NULL, oficial_original TINYINT NOT NULL, definitiva TINYINT NOT NULL,
 revision INT NOT NULL DEFAULT 1, UNIQUE(id_matricula,id_curso),
 FOREIGN KEY(id_matricula) REFERENCES matriculas(id), FOREIGN KEY(id_curso) REFERENCES cursos(id),
 CHECK(oficial_original BETWEEN 0 AND 20),CHECK(definitiva BETWEEN 0 AND 20)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE anuales_historial (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, id_anual INT NOT NULL, promedio DECIMAL(4,2) NOT NULL,
 original TINYINT NOT NULL, definitiva TINYINT NOT NULL, id_actor INT NOT NULL,
 motivo VARCHAR(500) NOT NULL, fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(id_anual) REFERENCES resultados_anuales(id), FOREIGN KEY(id_actor) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE sesiones_asistencia (
 id INT PRIMARY KEY AUTO_INCREMENT, id_horario INT NOT NULL, fecha DATE NOT NULL, id_trimestre INT NOT NULL,
 UNIQUE(id_horario,fecha), FOREIGN KEY(id_horario) REFERENCES horarios_clase(id), FOREIGN KEY(id_trimestre) REFERENCES trimestres(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE asistencias_clase (
 id INT PRIMARY KEY AUTO_INCREMENT, id_sesion INT NOT NULL, id_matricula INT NOT NULL,
 estado VARCHAR(12) NOT NULL DEFAULT 'PENDIENTE', motivo VARCHAR(500) NOT NULL DEFAULT '',
 UNIQUE(id_sesion,id_matricula), FOREIGN KEY(id_sesion) REFERENCES sesiones_asistencia(id), FOREIGN KEY(id_matricula) REFERENCES matriculas(id),
 CHECK(estado IN ('PRESENTE','TARDANZA','AUSENTE','JUSTIFICADO','PENDIENTE')),
 CHECK(estado<>'JUSTIFICADO' OR CHAR_LENGTH(TRIM(motivo))>=5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE asistencias_historial (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, id_asistencia INT NOT NULL, anterior VARCHAR(12) NOT NULL,
 nueva VARCHAR(12) NOT NULL, motivo_anterior VARCHAR(500) NOT NULL, motivo_nuevo VARCHAR(500) NOT NULL,
 id_actor INT NOT NULL, fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(id_asistencia) REFERENCES asistencias_clase(id), FOREIGN KEY(id_actor) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE recuperaciones_anuales (
 id INT PRIMARY KEY AUTO_INCREMENT, id_anual INT NOT NULL UNIQUE, id_politica INT NOT NULL,
 limite DATE NOT NULL, nota DECIMAL(4,2) NULL, propuesta TINYINT NULL,
 estado VARCHAR(20) NOT NULL DEFAULT 'AUTORIZADA', id_director INT NOT NULL, id_docente INT NULL,
 motivo VARCHAR(500) NOT NULL, resolucion VARCHAR(500) NULL,
 FOREIGN KEY(id_anual) REFERENCES resultados_anuales(id), FOREIGN KEY(id_politica) REFERENCES politicas_recuperacion(id),
 FOREIGN KEY(id_director) REFERENCES usuarios(id), FOREIGN KEY(id_docente) REFERENCES usuarios(id),
 CHECK(nota IS NULL OR nota BETWEEN 0 AND 20), CHECK(propuesta IS NULL OR propuesta BETWEEN 0 AND 20),
 CHECK(estado IN ('AUTORIZADA','PRESENTADA','APROBADA','RECHAZADA','REVISION'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE recuperaciones_historial (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, id_recuperacion INT NOT NULL, nota DECIMAL(4,2) NULL,
 propuesta TINYINT NULL, estado VARCHAR(20) NOT NULL, limite DATE NOT NULL,
 id_actor INT NOT NULL, motivo VARCHAR(500) NOT NULL, fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(id_recuperacion) REFERENCES recuperaciones_anuales(id), FOREIGN KEY(id_actor) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
