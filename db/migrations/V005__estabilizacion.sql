-- V005 aditiva: cierre global, revisiones y anulación sin borrar historial.
CREATE TABLE cierres_anuales (
 id_anio INT PRIMARY KEY, cerrado BOOLEAN NOT NULL DEFAULT FALSE, revision INT NOT NULL DEFAULT 1,
 id_actor INT NOT NULL, motivo VARCHAR(500) NOT NULL, fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(id_anio) REFERENCES anios_escolares(id), FOREIGN KEY(id_actor) REFERENCES usuarios(id), CHECK(CHAR_LENGTH(TRIM(motivo))>=5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE revisiones_actas (
 id_acta INT PRIMARY KEY, pendiente BOOLEAN NOT NULL DEFAULT TRUE,
 id_actor INT NOT NULL, motivo VARCHAR(500) NOT NULL, fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(id_acta) REFERENCES actas(id), FOREIGN KEY(id_actor) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE anulaciones_evaluaciones (
 id INT PRIMARY KEY AUTO_INCREMENT, id_evaluacion INT NOT NULL UNIQUE, estado VARCHAR(12) NOT NULL DEFAULT 'PENDIENTE',
 id_solicitante INT NOT NULL, id_director INT NULL, motivo VARCHAR(500) NOT NULL, resolucion VARCHAR(500) NULL,
 fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), resuelta_en TIMESTAMP(6) NULL,
 FOREIGN KEY(id_evaluacion) REFERENCES evaluaciones_academicas(id), FOREIGN KEY(id_solicitante) REFERENCES usuarios(id),
 FOREIGN KEY(id_director) REFERENCES usuarios(id),CHECK(estado IN ('PENDIENTE','APROBADA','RECHAZADA'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE eventos_academicos (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, id_anio INT NOT NULL, id_acta INT NULL, id_evaluacion INT NULL, id_matricula INT NULL,
 accion VARCHAR(40) NOT NULL, id_actor INT NOT NULL, motivo VARCHAR(500) NOT NULL,
 fecha TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(id_anio) REFERENCES anios_escolares(id),FOREIGN KEY(id_acta) REFERENCES actas(id),
 FOREIGN KEY(id_evaluacion) REFERENCES evaluaciones_academicas(id),FOREIGN KEY(id_matricula) REFERENCES matriculas(id),
 FOREIGN KEY(id_actor) REFERENCES usuarios(id),CHECK(CHAR_LENGTH(TRIM(motivo))>=5),INDEX ix_eventos_anio(id_anio,fecha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
