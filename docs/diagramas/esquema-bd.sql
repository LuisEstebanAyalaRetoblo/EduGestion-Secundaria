-- Solo estructura, sin datos ni cuentas. Orden FK verificado. Instalar con migraciones versionadas.

CREATE TABLE `anios_escolares` (
  `id` int NOT NULL AUTO_INCREMENT,
  `anio` smallint NOT NULL,
  `inicio` date NOT NULL,
  `fin` date NOT NULL,
  `estado` varchar(15) NOT NULL DEFAULT 'ABIERTO',
  PRIMARY KEY (`id`),
  UNIQUE KEY `anio` (`anio`),
  CONSTRAINT `anios_escolares_chk_1` CHECK ((`anio` between 2000 and 2200)),
  CONSTRAINT `anios_escolares_chk_2` CHECK ((`inicio` <= `fin`)),
  CONSTRAINT `anios_escolares_chk_3` CHECK ((`estado` in (_utf8mb4'PLANIFICADO',_utf8mb4'ABIERTO')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `aulas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `codigo` varchar(20) NOT NULL,
  `nombre` varchar(80) NOT NULL,
  `capacidad` smallint NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `codigo` (`codigo`),
  CONSTRAINT `aulas_chk_1` CHECK ((`capacidad` between 1 and 200))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `auth_intentos` (
  `clave` char(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `fallos` int NOT NULL DEFAULT '0',
  `ventana` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `bloqueado_hasta` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`clave`),
  CONSTRAINT `ck_fallos` CHECK ((`fallos` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `cursos` (
  `id` int NOT NULL AUTO_INCREMENT,
  `codigo` varchar(20) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `horas_semanales` decimal(4,1) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `codigo` (`codigo`),
  CONSTRAINT `cursos_chk_1` CHECK (((`horas_semanales` > 0) and (`horas_semanales` <= 40)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `grados` (
  `id` tinyint NOT NULL,
  `nombre` varchar(30) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `nombre` (`nombre`),
  CONSTRAINT `grados_chk_1` CHECK ((`id` between 1 and 5))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `personas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nombres` varchar(100) NOT NULL,
  `apellidos` varchar(100) NOT NULL,
  `tipo_documento` varchar(12) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `numero_documento` varchar(30) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `pais_emisor` char(2) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `fecha_nacimiento` date DEFAULT NULL,
  `correo` varchar(254) DEFAULT NULL,
  `telefono` varchar(25) DEFAULT NULL,
  `direccion` varchar(255) DEFAULT NULL,
  `creada_en` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_documento` (`tipo_documento`,`pais_emisor`,`numero_documento`),
  CONSTRAINT `ck_nombres` CHECK (((char_length(trim(`nombres`)) > 0) and (char_length(trim(`apellidos`)) > 0))),
  CONSTRAINT `ck_tipo_doc` CHECK ((`tipo_documento` in (_utf8mb4'DNI',_utf8mb4'CE',_utf8mb4'PASAPORTE')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `roles` (
  `id` int NOT NULL AUTO_INCREMENT,
  `codigo` varchar(20) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `codigo` (`codigo`),
  CONSTRAINT `ck_rol` CHECK ((`codigo` in (_utf8mb4'IT',_utf8mb4'DIRECTOR',_utf8mb4'DOCENTE',_utf8mb4'ESTUDIANTE')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `schema_migrations` (
  `version` int NOT NULL,
  `checksum` char(64) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
  `aplicada_en` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `apoderados` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_persona` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_persona` (`id_persona`),
  CONSTRAINT `apoderados_ibfk_1` FOREIGN KEY (`id_persona`) REFERENCES `personas` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `institucion` (
  `id` tinyint NOT NULL,
  `nombre` varchar(150) NOT NULL DEFAULT 'EduGestión Secundaria',
  `codigo_modular` varchar(20) DEFAULT NULL,
  `direccion` varchar(250) DEFAULT NULL,
  `telefono` varchar(30) DEFAULT NULL,
  `correo` varchar(254) DEFAULT NULL,
  `director` varchar(150) DEFAULT NULL,
  `id_anio_activo` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `id_anio_activo` (`id_anio_activo`),
  CONSTRAINT `institucion_ibfk_1` FOREIGN KEY (`id_anio_activo`) REFERENCES `anios_escolares` (`id`),
  CONSTRAINT `institucion_chk_1` CHECK ((`id` = 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `secciones` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_anio` int NOT NULL,
  `id_grado` tinyint NOT NULL,
  `id_aula` int NOT NULL,
  `nombre` varchar(10) NOT NULL,
  `capacidad` smallint NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_anio` (`id_anio`,`id_grado`,`nombre`),
  UNIQUE KEY `id` (`id`,`id_anio`),
  KEY `id_grado` (`id_grado`),
  KEY `id_aula` (`id_aula`),
  CONSTRAINT `secciones_ibfk_1` FOREIGN KEY (`id_anio`) REFERENCES `anios_escolares` (`id`),
  CONSTRAINT `secciones_ibfk_2` FOREIGN KEY (`id_grado`) REFERENCES `grados` (`id`),
  CONSTRAINT `secciones_ibfk_3` FOREIGN KEY (`id_aula`) REFERENCES `aulas` (`id`),
  CONSTRAINT `secciones_chk_1` CHECK ((`capacidad` between 1 and 200))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `trimestres` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_anio` int NOT NULL,
  `numero` tinyint NOT NULL,
  `inicio` date NOT NULL,
  `fin` date NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_anio` (`id_anio`,`numero`),
  CONSTRAINT `trimestres_ibfk_1` FOREIGN KEY (`id_anio`) REFERENCES `anios_escolares` (`id`),
  CONSTRAINT `trimestres_chk_1` CHECK ((`numero` between 1 and 3)),
  CONSTRAINT `trimestres_chk_2` CHECK ((`inicio` <= `fin`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `usuarios` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_persona` int DEFAULT NULL,
  `id_rol` int NOT NULL,
  `usuario` varchar(40) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
  `credencial_hash` varchar(255) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `debe_cambiar_clave` tinyint(1) NOT NULL DEFAULT '1',
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `auth_version` int NOT NULL DEFAULT '0',
  `creado_en` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `usuario` (`usuario`),
  UNIQUE KEY `id_persona` (`id_persona`),
  KEY `id_rol` (`id_rol`),
  CONSTRAINT `usuarios_ibfk_1` FOREIGN KEY (`id_persona`) REFERENCES `personas` (`id`),
  CONSTRAINT `usuarios_ibfk_2` FOREIGN KEY (`id_rol`) REFERENCES `roles` (`id`),
  CONSTRAINT `ck_auth_version` CHECK ((`auth_version` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `auditoria_eventos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `id_actor` int DEFAULT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `accion` varchar(50) NOT NULL,
  `entidad` varchar(30) NOT NULL,
  `entidad_id` varchar(64) NOT NULL,
  `cambios` json NOT NULL,
  `motivo` varchar(500) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_audit_entidad` (`entidad`,`entidad_id`,`fecha`),
  KEY `ix_audit_actor` (`id_actor`,`fecha`),
  CONSTRAINT `auditoria_eventos_ibfk_1` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `cierres_anuales` (
  `id_anio` int NOT NULL,
  `cerrado` tinyint(1) NOT NULL DEFAULT '0',
  `revision` int NOT NULL DEFAULT '1',
  `id_actor` int NOT NULL,
  `motivo` varchar(500) NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id_anio`),
  KEY `id_actor` (`id_actor`),
  CONSTRAINT `cierres_anuales_ibfk_1` FOREIGN KEY (`id_anio`) REFERENCES `anios_escolares` (`id`),
  CONSTRAINT `cierres_anuales_ibfk_2` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `cierres_anuales_chk_1` CHECK ((char_length(trim(`motivo`)) >= 5))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `comunicados` (
  `id` int NOT NULL AUTO_INCREMENT,
  `titulo` varchar(180) NOT NULL,
  `contenido` text NOT NULL,
  `fecha` date NOT NULL,
  `prioridad` varchar(12) NOT NULL,
  `estado` varchar(12) NOT NULL DEFAULT 'BORRADOR',
  `destino` varchar(15) NOT NULL,
  `id_grado` tinyint DEFAULT NULL,
  `id_seccion` int DEFAULT NULL,
  `version` int NOT NULL DEFAULT '1',
  `id_actor` int NOT NULL,
  `actualizado` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `id_grado` (`id_grado`),
  KEY `id_seccion` (`id_seccion`),
  KEY `id_actor` (`id_actor`),
  KEY `ix_comunicados` (`estado`,`fecha`,`prioridad`),
  CONSTRAINT `comunicados_ibfk_1` FOREIGN KEY (`id_grado`) REFERENCES `grados` (`id`),
  CONSTRAINT `comunicados_ibfk_2` FOREIGN KEY (`id_seccion`) REFERENCES `secciones` (`id`),
  CONSTRAINT `comunicados_ibfk_3` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `comunicados_chk_1` CHECK ((`prioridad` in (_utf8mb4'NORMAL',_utf8mb4'IMPORTANTE',_utf8mb4'URGENTE'))),
  CONSTRAINT `comunicados_chk_2` CHECK ((`estado` in (_utf8mb4'BORRADOR',_utf8mb4'PUBLICADO',_utf8mb4'ARCHIVADO'))),
  CONSTRAINT `comunicados_chk_3` CHECK ((`destino` in (_utf8mb4'INSTITUCION',_utf8mb4'DOCENTES',_utf8mb4'ESTUDIANTES',_utf8mb4'GRADO',_utf8mb4'SECCION'))),
  CONSTRAINT `comunicados_chk_4` CHECK ((((`destino` = _utf8mb4'GRADO') and (`id_grado` is not null) and (`id_seccion` is null)) or ((`destino` = _utf8mb4'SECCION') and (`id_seccion` is not null) and (`id_grado` is null)) or ((`destino` in (_utf8mb4'INSTITUCION',_utf8mb4'DOCENTES',_utf8mb4'ESTUDIANTES')) and (`id_grado` is null) and (`id_seccion` is null)))),
  CONSTRAINT `comunicados_chk_5` CHECK ((`version` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `docentes` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_persona` int NOT NULL,
  `id_usuario` int NOT NULL,
  `codigo` varchar(30) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
  `especialidad` varchar(150) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_persona` (`id_persona`),
  UNIQUE KEY `id_usuario` (`id_usuario`),
  UNIQUE KEY `codigo` (`codigo`),
  CONSTRAINT `docentes_ibfk_1` FOREIGN KEY (`id_persona`) REFERENCES `personas` (`id`),
  CONSTRAINT `docentes_ibfk_2` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `estudiantes` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_persona` int NOT NULL,
  `id_usuario` int NOT NULL,
  `codigo` varchar(30) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_persona` (`id_persona`),
  UNIQUE KEY `id_usuario` (`id_usuario`),
  UNIQUE KEY `codigo` (`codigo`),
  CONSTRAINT `estudiantes_ibfk_1` FOREIGN KEY (`id_persona`) REFERENCES `personas` (`id`),
  CONSTRAINT `estudiantes_ibfk_2` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `ofertas_academicas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_seccion` int NOT NULL,
  `id_curso` int NOT NULL,
  `horas_semanales` decimal(4,1) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_seccion` (`id_seccion`,`id_curso`),
  KEY `id_curso` (`id_curso`),
  CONSTRAINT `ofertas_academicas_ibfk_1` FOREIGN KEY (`id_seccion`) REFERENCES `secciones` (`id`),
  CONSTRAINT `ofertas_academicas_ibfk_2` FOREIGN KEY (`id_curso`) REFERENCES `cursos` (`id`),
  CONSTRAINT `ofertas_academicas_chk_1` CHECK (((`horas_semanales` > 0) and (`horas_semanales` <= 40)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `politicas_recuperacion` (
  `id` int NOT NULL AUTO_INCREMENT,
  `modalidad` char(1) NOT NULL,
  `id_actor` int NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `id_actor` (`id_actor`),
  CONSTRAINT `politicas_recuperacion_ibfk_1` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `politicas_recuperacion_chk_1` CHECK ((`modalidad` in (_utf8mb4'A',_utf8mb4'B',_utf8mb4'C')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `rubricas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `tareas` decimal(5,2) NOT NULL,
  `practicas` decimal(5,2) NOT NULL,
  `examenes` decimal(5,2) NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `id_actor` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `id_actor` (`id_actor`),
  CONSTRAINT `rubricas_ibfk_1` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `rubricas_chk_1` CHECK (((`tareas` >= 0) and (`practicas` >= 0) and (`examenes` >= 0) and (((`tareas` + `practicas`) + `examenes`) = 100)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `actas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_oferta` int NOT NULL,
  `id_trimestre` int NOT NULL,
  `id_rubrica` int NOT NULL,
  `estado` varchar(15) NOT NULL DEFAULT 'ABIERTO',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_oferta` (`id_oferta`,`id_trimestre`),
  KEY `id_trimestre` (`id_trimestre`),
  KEY `id_rubrica` (`id_rubrica`),
  CONSTRAINT `actas_ibfk_1` FOREIGN KEY (`id_oferta`) REFERENCES `ofertas_academicas` (`id`),
  CONSTRAINT `actas_ibfk_2` FOREIGN KEY (`id_trimestre`) REFERENCES `trimestres` (`id`),
  CONSTRAINT `actas_ibfk_3` FOREIGN KEY (`id_rubrica`) REFERENCES `rubricas` (`id`),
  CONSTRAINT `actas_chk_1` CHECK ((`estado` in (_utf8mb4'ABIERTO',_utf8mb4'SOLICITADO',_utf8mb4'CERRADO')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `asignaciones_docentes` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_oferta` int NOT NULL,
  `id_docente` int NOT NULL,
  `inicio` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `fin` timestamp(6) NULL DEFAULT NULL,
  `motivo` varchar(500) NOT NULL,
  `oferta_vigente` int GENERATED ALWAYS AS (if((`fin` is null),`id_oferta`,NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `oferta_vigente` (`oferta_vigente`),
  KEY `id_oferta` (`id_oferta`),
  KEY `ix_carga` (`id_docente`,`fin`),
  CONSTRAINT `asignaciones_docentes_ibfk_1` FOREIGN KEY (`id_oferta`) REFERENCES `ofertas_academicas` (`id`),
  CONSTRAINT `asignaciones_docentes_ibfk_2` FOREIGN KEY (`id_docente`) REFERENCES `docentes` (`id`),
  CONSTRAINT `asignaciones_docentes_chk_1` CHECK (((`fin` is null) or (`fin` >= `inicio`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `autorizaciones_cupo` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_estudiante` int NOT NULL,
  `id_seccion` int NOT NULL,
  `id_director` int NOT NULL,
  `motivo` varchar(500) NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `id_estudiante` (`id_estudiante`),
  KEY `id_seccion` (`id_seccion`),
  KEY `id_director` (`id_director`),
  CONSTRAINT `autorizaciones_cupo_ibfk_1` FOREIGN KEY (`id_estudiante`) REFERENCES `estudiantes` (`id`),
  CONSTRAINT `autorizaciones_cupo_ibfk_2` FOREIGN KEY (`id_seccion`) REFERENCES `secciones` (`id`),
  CONSTRAINT `autorizaciones_cupo_ibfk_3` FOREIGN KEY (`id_director`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `autorizaciones_cupo_chk_1` CHECK ((char_length(trim(`motivo`)) >= 10))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `comunicados_versiones` (
  `id_comunicado` int NOT NULL,
  `version` int NOT NULL,
  `titulo` varchar(180) NOT NULL,
  `contenido` text NOT NULL,
  `fecha` date NOT NULL,
  `prioridad` varchar(12) NOT NULL,
  `estado` varchar(12) NOT NULL,
  `destino` varchar(15) NOT NULL,
  `id_grado` tinyint DEFAULT NULL,
  `id_seccion` int DEFAULT NULL,
  `id_actor` int NOT NULL,
  `registrado` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id_comunicado`,`version`),
  KEY `id_actor` (`id_actor`),
  CONSTRAINT `comunicados_versiones_ibfk_1` FOREIGN KEY (`id_comunicado`) REFERENCES `comunicados` (`id`),
  CONSTRAINT `comunicados_versiones_ibfk_2` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `configuracion_operativa` (
  `id` tinyint NOT NULL,
  `id_rubrica` int NOT NULL,
  `id_politica` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `id_rubrica` (`id_rubrica`),
  KEY `id_politica` (`id_politica`),
  CONSTRAINT `configuracion_operativa_ibfk_1` FOREIGN KEY (`id_rubrica`) REFERENCES `rubricas` (`id`),
  CONSTRAINT `configuracion_operativa_ibfk_2` FOREIGN KEY (`id_politica`) REFERENCES `politicas_recuperacion` (`id`),
  CONSTRAINT `configuracion_operativa_chk_1` CHECK ((`id` = 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `estudiante_apoderado` (
  `id_estudiante` int NOT NULL,
  `id_apoderado` int NOT NULL,
  `parentesco` varchar(40) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_estudiante`,`id_apoderado`),
  KEY `id_apoderado` (`id_apoderado`),
  CONSTRAINT `estudiante_apoderado_ibfk_1` FOREIGN KEY (`id_estudiante`) REFERENCES `estudiantes` (`id`),
  CONSTRAINT `estudiante_apoderado_ibfk_2` FOREIGN KEY (`id_apoderado`) REFERENCES `apoderados` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `tutorias` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_seccion` int NOT NULL,
  `id_docente` int NOT NULL,
  `inicio` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `fin` timestamp(6) NULL DEFAULT NULL,
  `motivo` varchar(500) NOT NULL,
  `seccion_vigente` int GENERATED ALWAYS AS (if((`fin` is null),`id_seccion`,NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `seccion_vigente` (`seccion_vigente`),
  KEY `id_seccion` (`id_seccion`),
  KEY `ix_tutor` (`id_docente`,`fin`),
  CONSTRAINT `tutorias_ibfk_1` FOREIGN KEY (`id_seccion`) REFERENCES `secciones` (`id`),
  CONSTRAINT `tutorias_ibfk_2` FOREIGN KEY (`id_docente`) REFERENCES `docentes` (`id`),
  CONSTRAINT `tutorias_chk_1` CHECK (((`fin` is null) or (`fin` >= `inicio`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `comunicados_lecturas` (
  `id_comunicado` int NOT NULL,
  `version` int NOT NULL,
  `id_usuario` int NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id_comunicado`,`version`,`id_usuario`),
  KEY `id_usuario` (`id_usuario`),
  CONSTRAINT `comunicados_lecturas_ibfk_1` FOREIGN KEY (`id_comunicado`, `version`) REFERENCES `comunicados_versiones` (`id_comunicado`, `version`),
  CONSTRAINT `comunicados_lecturas_ibfk_2` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `evaluaciones_academicas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_acta` int NOT NULL,
  `categoria` varchar(12) NOT NULL,
  `titulo` varchar(150) NOT NULL,
  `descripcion` varchar(1000) NOT NULL,
  `fecha` date NOT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_evaluaciones` (`id_acta`,`categoria`,`fecha`),
  CONSTRAINT `evaluaciones_academicas_ibfk_1` FOREIGN KEY (`id_acta`) REFERENCES `actas` (`id`),
  CONSTRAINT `evaluaciones_academicas_chk_1` CHECK ((`categoria` in (_utf8mb4'TAREAS',_utf8mb4'PRACTICAS',_utf8mb4'EXAMENES')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `horarios_clase` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_asignacion` int NOT NULL,
  `id_aula` int NOT NULL,
  `dia` tinyint NOT NULL,
  `inicio` time NOT NULL,
  `fin` time NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  KEY `id_asignacion` (`id_asignacion`),
  KEY `ix_horario` (`dia`,`activo`,`inicio`,`fin`),
  KEY `ix_aula_hora` (`id_aula`,`dia`,`activo`),
  CONSTRAINT `horarios_clase_ibfk_1` FOREIGN KEY (`id_asignacion`) REFERENCES `asignaciones_docentes` (`id`),
  CONSTRAINT `horarios_clase_ibfk_2` FOREIGN KEY (`id_aula`) REFERENCES `aulas` (`id`),
  CONSTRAINT `horarios_clase_chk_1` CHECK ((`dia` between 1 and 7)),
  CONSTRAINT `horarios_clase_chk_2` CHECK ((`inicio` < `fin`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `matriculas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_estudiante` int NOT NULL,
  `id_anio` int NOT NULL,
  `id_apoderado_principal` int NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `estado` varchar(15) NOT NULL DEFAULT 'ACTIVA',
  `motivo_estado` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_estudiante` (`id_estudiante`,`id_anio`),
  UNIQUE KEY `id` (`id`,`id_anio`),
  KEY `id_anio` (`id_anio`),
  KEY `id_estudiante_2` (`id_estudiante`,`id_apoderado_principal`),
  CONSTRAINT `matriculas_ibfk_1` FOREIGN KEY (`id_estudiante`) REFERENCES `estudiantes` (`id`),
  CONSTRAINT `matriculas_ibfk_2` FOREIGN KEY (`id_anio`) REFERENCES `anios_escolares` (`id`),
  CONSTRAINT `matriculas_ibfk_3` FOREIGN KEY (`id_estudiante`, `id_apoderado_principal`) REFERENCES `estudiante_apoderado` (`id_estudiante`, `id_apoderado`),
  CONSTRAINT `matriculas_chk_1` CHECK ((`estado` in (_utf8mb4'ACTIVA',_utf8mb4'RETIRADA')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `revisiones_actas` (
  `id_acta` int NOT NULL,
  `pendiente` tinyint(1) NOT NULL DEFAULT '1',
  `id_actor` int NOT NULL,
  `motivo` varchar(500) NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id_acta`),
  KEY `id_actor` (`id_actor`),
  CONSTRAINT `revisiones_actas_ibfk_1` FOREIGN KEY (`id_acta`) REFERENCES `actas` (`id`),
  CONSTRAINT `revisiones_actas_ibfk_2` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `anulaciones_evaluaciones` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_evaluacion` int NOT NULL,
  `estado` varchar(12) NOT NULL DEFAULT 'PENDIENTE',
  `id_solicitante` int NOT NULL,
  `id_director` int DEFAULT NULL,
  `motivo` varchar(500) NOT NULL,
  `resolucion` varchar(500) DEFAULT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `resuelta_en` timestamp(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_evaluacion` (`id_evaluacion`),
  KEY `id_solicitante` (`id_solicitante`),
  KEY `id_director` (`id_director`),
  CONSTRAINT `anulaciones_evaluaciones_ibfk_1` FOREIGN KEY (`id_evaluacion`) REFERENCES `evaluaciones_academicas` (`id`),
  CONSTRAINT `anulaciones_evaluaciones_ibfk_2` FOREIGN KEY (`id_solicitante`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `anulaciones_evaluaciones_ibfk_3` FOREIGN KEY (`id_director`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `anulaciones_evaluaciones_chk_1` CHECK ((`estado` in (_utf8mb4'PENDIENTE',_utf8mb4'APROBADA',_utf8mb4'RECHAZADA')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `eventos_academicos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `id_anio` int NOT NULL,
  `id_acta` int DEFAULT NULL,
  `id_evaluacion` int DEFAULT NULL,
  `id_matricula` int DEFAULT NULL,
  `accion` varchar(40) NOT NULL,
  `id_actor` int NOT NULL,
  `motivo` varchar(500) NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `id_acta` (`id_acta`),
  KEY `id_evaluacion` (`id_evaluacion`),
  KEY `id_matricula` (`id_matricula`),
  KEY `id_actor` (`id_actor`),
  KEY `ix_eventos_anio` (`id_anio`,`fecha`),
  CONSTRAINT `eventos_academicos_ibfk_1` FOREIGN KEY (`id_anio`) REFERENCES `anios_escolares` (`id`),
  CONSTRAINT `eventos_academicos_ibfk_2` FOREIGN KEY (`id_acta`) REFERENCES `actas` (`id`),
  CONSTRAINT `eventos_academicos_ibfk_3` FOREIGN KEY (`id_evaluacion`) REFERENCES `evaluaciones_academicas` (`id`),
  CONSTRAINT `eventos_academicos_ibfk_4` FOREIGN KEY (`id_matricula`) REFERENCES `matriculas` (`id`),
  CONSTRAINT `eventos_academicos_ibfk_5` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `eventos_academicos_chk_1` CHECK ((char_length(trim(`motivo`)) >= 5))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `historial_secciones` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_matricula` int NOT NULL,
  `id_anio` int NOT NULL,
  `id_seccion` int NOT NULL,
  `inicio` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `fin` timestamp(6) NULL DEFAULT NULL,
  `motivo` varchar(500) NOT NULL,
  `id_actor` int NOT NULL,
  `id_autorizacion_cupo` int DEFAULT NULL,
  `matricula_vigente` int GENERATED ALWAYS AS (if((`fin` is null),`id_matricula`,NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `matricula_vigente` (`matricula_vigente`),
  KEY `id_matricula` (`id_matricula`,`id_anio`),
  KEY `id_seccion` (`id_seccion`,`id_anio`),
  KEY `id_actor` (`id_actor`),
  KEY `id_autorizacion_cupo` (`id_autorizacion_cupo`),
  KEY `ix_ocupacion` (`id_seccion`,`fin`,`id_matricula`),
  CONSTRAINT `historial_secciones_ibfk_1` FOREIGN KEY (`id_matricula`, `id_anio`) REFERENCES `matriculas` (`id`, `id_anio`),
  CONSTRAINT `historial_secciones_ibfk_2` FOREIGN KEY (`id_seccion`, `id_anio`) REFERENCES `secciones` (`id`, `id_anio`),
  CONSTRAINT `historial_secciones_ibfk_3` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `historial_secciones_ibfk_4` FOREIGN KEY (`id_autorizacion_cupo`) REFERENCES `autorizaciones_cupo` (`id`),
  CONSTRAINT `historial_secciones_chk_1` CHECK (((`fin` is null) or (`fin` >= `inicio`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `notas_academicas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_evaluacion` int NOT NULL,
  `id_matricula` int NOT NULL,
  `nota` decimal(4,2) DEFAULT NULL,
  `publicada` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_evaluacion` (`id_evaluacion`,`id_matricula`),
  KEY `id_matricula` (`id_matricula`),
  CONSTRAINT `notas_academicas_ibfk_1` FOREIGN KEY (`id_evaluacion`) REFERENCES `evaluaciones_academicas` (`id`),
  CONSTRAINT `notas_academicas_ibfk_2` FOREIGN KEY (`id_matricula`) REFERENCES `matriculas` (`id`),
  CONSTRAINT `notas_academicas_chk_1` CHECK (((`nota` is null) or (`nota` between 0 and 20))),
  CONSTRAINT `notas_academicas_chk_2` CHECK (((`publicada` = 0) or (`nota` is not null)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `resultados_anuales` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_matricula` int NOT NULL,
  `id_curso` int NOT NULL,
  `promedio` decimal(4,2) NOT NULL,
  `oficial_original` tinyint NOT NULL,
  `definitiva` tinyint NOT NULL,
  `revision` int NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_matricula` (`id_matricula`,`id_curso`),
  KEY `id_curso` (`id_curso`),
  CONSTRAINT `resultados_anuales_ibfk_1` FOREIGN KEY (`id_matricula`) REFERENCES `matriculas` (`id`),
  CONSTRAINT `resultados_anuales_ibfk_2` FOREIGN KEY (`id_curso`) REFERENCES `cursos` (`id`),
  CONSTRAINT `resultados_anuales_chk_1` CHECK ((`oficial_original` between 0 and 20)),
  CONSTRAINT `resultados_anuales_chk_2` CHECK ((`definitiva` between 0 and 20))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `resultados_trimestrales` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_acta` int NOT NULL,
  `id_matricula` int NOT NULL,
  `promedio_calculado` decimal(24,16) NOT NULL,
  `promedio_visible` decimal(4,2) NOT NULL,
  `oficial` tinyint NOT NULL,
  `revision` int NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_acta` (`id_acta`,`id_matricula`),
  KEY `id_matricula` (`id_matricula`),
  CONSTRAINT `resultados_trimestrales_ibfk_1` FOREIGN KEY (`id_acta`) REFERENCES `actas` (`id`),
  CONSTRAINT `resultados_trimestrales_ibfk_2` FOREIGN KEY (`id_matricula`) REFERENCES `matriculas` (`id`),
  CONSTRAINT `resultados_trimestrales_chk_1` CHECK ((`oficial` between 0 and 20))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `sesiones_asistencia` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_horario` int NOT NULL,
  `fecha` date NOT NULL,
  `id_trimestre` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_horario` (`id_horario`,`fecha`),
  KEY `id_trimestre` (`id_trimestre`),
  CONSTRAINT `sesiones_asistencia_ibfk_1` FOREIGN KEY (`id_horario`) REFERENCES `horarios_clase` (`id`),
  CONSTRAINT `sesiones_asistencia_ibfk_2` FOREIGN KEY (`id_trimestre`) REFERENCES `trimestres` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `anuales_historial` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `id_anual` int NOT NULL,
  `promedio` decimal(4,2) NOT NULL,
  `original` tinyint NOT NULL,
  `definitiva` tinyint NOT NULL,
  `id_actor` int NOT NULL,
  `motivo` varchar(500) NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `id_anual` (`id_anual`),
  KEY `id_actor` (`id_actor`),
  CONSTRAINT `anuales_historial_ibfk_1` FOREIGN KEY (`id_anual`) REFERENCES `resultados_anuales` (`id`),
  CONSTRAINT `anuales_historial_ibfk_2` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `asistencias_clase` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_sesion` int NOT NULL,
  `id_matricula` int NOT NULL,
  `estado` varchar(12) NOT NULL DEFAULT 'PENDIENTE',
  `motivo` varchar(500) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_sesion` (`id_sesion`,`id_matricula`),
  KEY `id_matricula` (`id_matricula`),
  CONSTRAINT `asistencias_clase_ibfk_1` FOREIGN KEY (`id_sesion`) REFERENCES `sesiones_asistencia` (`id`),
  CONSTRAINT `asistencias_clase_ibfk_2` FOREIGN KEY (`id_matricula`) REFERENCES `matriculas` (`id`),
  CONSTRAINT `asistencias_clase_chk_1` CHECK ((`estado` in (_utf8mb4'PRESENTE',_utf8mb4'TARDANZA',_utf8mb4'AUSENTE',_utf8mb4'JUSTIFICADO',_utf8mb4'PENDIENTE'))),
  CONSTRAINT `asistencias_clase_chk_2` CHECK (((`estado` <> _utf8mb4'JUSTIFICADO') or (char_length(trim(`motivo`)) >= 5)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `notas_historial` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `id_nota` int NOT NULL,
  `anterior` decimal(4,2) DEFAULT NULL,
  `nueva` decimal(4,2) DEFAULT NULL,
  `publicada_anterior` tinyint(1) NOT NULL,
  `publicada_nueva` tinyint(1) NOT NULL,
  `id_actor` int NOT NULL,
  `motivo` varchar(500) NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `id_nota` (`id_nota`),
  KEY `id_actor` (`id_actor`),
  CONSTRAINT `notas_historial_ibfk_1` FOREIGN KEY (`id_nota`) REFERENCES `notas_academicas` (`id`),
  CONSTRAINT `notas_historial_ibfk_2` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `recuperaciones_anuales` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_anual` int NOT NULL,
  `id_politica` int NOT NULL,
  `limite` date NOT NULL,
  `nota` decimal(4,2) DEFAULT NULL,
  `propuesta` tinyint DEFAULT NULL,
  `estado` varchar(20) NOT NULL DEFAULT 'AUTORIZADA',
  `id_director` int NOT NULL,
  `id_docente` int DEFAULT NULL,
  `motivo` varchar(500) NOT NULL,
  `resolucion` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_anual` (`id_anual`),
  KEY `id_politica` (`id_politica`),
  KEY `id_director` (`id_director`),
  KEY `id_docente` (`id_docente`),
  CONSTRAINT `recuperaciones_anuales_ibfk_1` FOREIGN KEY (`id_anual`) REFERENCES `resultados_anuales` (`id`),
  CONSTRAINT `recuperaciones_anuales_ibfk_2` FOREIGN KEY (`id_politica`) REFERENCES `politicas_recuperacion` (`id`),
  CONSTRAINT `recuperaciones_anuales_ibfk_3` FOREIGN KEY (`id_director`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `recuperaciones_anuales_ibfk_4` FOREIGN KEY (`id_docente`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `recuperaciones_anuales_chk_1` CHECK (((`nota` is null) or (`nota` between 0 and 20))),
  CONSTRAINT `recuperaciones_anuales_chk_2` CHECK (((`propuesta` is null) or (`propuesta` between 0 and 20))),
  CONSTRAINT `recuperaciones_anuales_chk_3` CHECK ((`estado` in (_utf8mb4'AUTORIZADA',_utf8mb4'PRESENTADA',_utf8mb4'APROBADA',_utf8mb4'RECHAZADA',_utf8mb4'REVISION')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `resultados_historial` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `id_resultado` int NOT NULL,
  `calculado` decimal(24,16) NOT NULL,
  `visible` decimal(4,2) NOT NULL,
  `oficial` tinyint NOT NULL,
  `id_actor` int NOT NULL,
  `motivo` varchar(500) NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `id_resultado` (`id_resultado`),
  KEY `id_actor` (`id_actor`),
  CONSTRAINT `resultados_historial_ibfk_1` FOREIGN KEY (`id_resultado`) REFERENCES `resultados_trimestrales` (`id`),
  CONSTRAINT `resultados_historial_ibfk_2` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `solicitudes_academicas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `tipo` varchar(12) NOT NULL,
  `id_acta` int NOT NULL,
  `id_nota` int DEFAULT NULL,
  `anterior` decimal(4,2) DEFAULT NULL,
  `propuesta` decimal(4,2) DEFAULT NULL,
  `motivo` varchar(500) NOT NULL,
  `estado` varchar(15) NOT NULL DEFAULT 'PENDIENTE',
  `id_solicitante` int NOT NULL,
  `id_resolutor` int DEFAULT NULL,
  `resolucion` varchar(500) DEFAULT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `resuelta_en` timestamp(6) NULL DEFAULT NULL,
  `cierre_pendiente` int GENERATED ALWAYS AS (if(((`tipo` = _utf8mb4'CIERRE') and (`estado` = _utf8mb4'PENDIENTE')),`id_acta`,NULL)) STORED,
  `nota_pendiente` int GENERATED ALWAYS AS (if(((`tipo` = _utf8mb4'CORRECCION') and (`estado` = _utf8mb4'PENDIENTE')),`id_nota`,NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `cierre_pendiente` (`cierre_pendiente`),
  UNIQUE KEY `nota_pendiente` (`nota_pendiente`),
  KEY `id_acta` (`id_acta`),
  KEY `id_nota` (`id_nota`),
  KEY `id_solicitante` (`id_solicitante`),
  KEY `id_resolutor` (`id_resolutor`),
  CONSTRAINT `solicitudes_academicas_ibfk_1` FOREIGN KEY (`id_acta`) REFERENCES `actas` (`id`),
  CONSTRAINT `solicitudes_academicas_ibfk_2` FOREIGN KEY (`id_nota`) REFERENCES `notas_academicas` (`id`),
  CONSTRAINT `solicitudes_academicas_ibfk_3` FOREIGN KEY (`id_solicitante`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `solicitudes_academicas_ibfk_4` FOREIGN KEY (`id_resolutor`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `solicitudes_academicas_chk_1` CHECK ((`tipo` in (_utf8mb4'CIERRE',_utf8mb4'CORRECCION'))),
  CONSTRAINT `solicitudes_academicas_chk_2` CHECK ((`estado` in (_utf8mb4'PENDIENTE',_utf8mb4'APROBADA',_utf8mb4'RECHAZADA',_utf8mb4'RETIRADA'))),
  CONSTRAINT `solicitudes_academicas_chk_3` CHECK (((`tipo` = _utf8mb4'CIERRE') or ((`id_nota` is not null) and (`anterior` between 0 and 20) and (`propuesta` between 0 and 20))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `asistencias_historial` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `id_asistencia` int NOT NULL,
  `anterior` varchar(12) NOT NULL,
  `nueva` varchar(12) NOT NULL,
  `motivo_anterior` varchar(500) NOT NULL,
  `motivo_nuevo` varchar(500) NOT NULL,
  `id_actor` int NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `id_asistencia` (`id_asistencia`),
  KEY `id_actor` (`id_actor`),
  CONSTRAINT `asistencias_historial_ibfk_1` FOREIGN KEY (`id_asistencia`) REFERENCES `asistencias_clase` (`id`),
  CONSTRAINT `asistencias_historial_ibfk_2` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `recuperaciones_historial` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `id_recuperacion` int NOT NULL,
  `nota` decimal(4,2) DEFAULT NULL,
  `propuesta` tinyint DEFAULT NULL,
  `estado` varchar(20) NOT NULL,
  `limite` date NOT NULL,
  `id_actor` int NOT NULL,
  `motivo` varchar(500) NOT NULL,
  `fecha` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `id_recuperacion` (`id_recuperacion`),
  KEY `id_actor` (`id_actor`),
  CONSTRAINT `recuperaciones_historial_ibfk_1` FOREIGN KEY (`id_recuperacion`) REFERENCES `recuperaciones_anuales` (`id`),
  CONSTRAINT `recuperaciones_historial_ibfk_2` FOREIGN KEY (`id_actor`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
