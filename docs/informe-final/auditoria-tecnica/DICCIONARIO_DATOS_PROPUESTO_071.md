# 1. Diccionario físico propuesto del esquema consolidado

**Estado:** propuesta local pendiente de autorización; no incorporada a Google Docs. Fuente: `docs/diagramas/esquema-bd.sql`, estructura hasta 07.1. La revisión no consultó MySQL ni ejecutó migraciones.

Este diccionario describe 48 tablas, 316 columnas y 88 restricciones FK. Complementa la tabla de agrupaciones del informe; no duplica la explicación conceptual relacional. Los nombres de campos de identidad o credenciales son metadatos, no valores personales ni secretos.

Las restricciones compuestas se aplican al conjunto de columnas indicado. Una FK no equivale por sí sola a una regla de cupo, autorización o cierre; esas reglas se documentan en los servicios. «NULL» es admisión física de ausencia, no permiso para omitir datos en todos los formularios.

## 1.1 anios_escolares

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `anio` | `smallint` | No | UNIQUE (anio) | `NOT NULL` |
| `inicio` | `date` | No | — | `NOT NULL` |
| `fin` | `date` | No | — | `NOT NULL` |
| `estado` | `varchar(15)` | No | — | `NOT NULL DEFAULT 'ABIERTO'` |

**CHECK del DDL:**

- `CONSTRAINT `anios_escolares_chk_1` CHECK ((`anio` between 2000 and 2200))`
- `CONSTRAINT `anios_escolares_chk_2` CHECK ((`inicio` <= `fin`))`
- `CONSTRAINT `anios_escolares_chk_3` CHECK ((`estado` in (_utf8mb4'PLANIFICADO',_utf8mb4'ABIERTO')))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.2 aulas

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `codigo` | `varchar(20)` | No | UNIQUE (codigo) | `NOT NULL` |
| `nombre` | `varchar(80)` | No | — | `NOT NULL` |
| `capacidad` | `smallint` | No | — | `NOT NULL` |
| `activo` | `tinyint(1)` | No | — | `NOT NULL DEFAULT '1'` |

**CHECK del DDL:**

- `CONSTRAINT `aulas_chk_1` CHECK ((`capacidad` between 1 and 200))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.3 auth_intentos

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `clave` | `char(64)` | No | PK | `CHARACTER SET ascii COLLATE ascii_bin NOT NULL` |
| `fallos` | `int` | No | — | `NOT NULL DEFAULT '0'` |
| `ventana` | `timestamp` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP` |
| `bloqueado_hasta` | `timestamp` | Sí | — | `NULL DEFAULT NULL` |

**CHECK del DDL:**

- `CONSTRAINT `ck_fallos` CHECK ((`fallos` >= 0))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.4 cursos

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `codigo` | `varchar(20)` | No | UNIQUE (codigo) | `NOT NULL` |
| `nombre` | `varchar(100)` | No | — | `NOT NULL` |
| `horas_semanales` | `decimal(4,1)` | No | — | `NOT NULL` |
| `activo` | `tinyint(1)` | No | — | `NOT NULL DEFAULT '1'` |

**CHECK del DDL:**

- `CONSTRAINT `cursos_chk_1` CHECK (((`horas_semanales` > 0) and (`horas_semanales` <= 40)))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.5 grados

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `tinyint` | No | PK | `NOT NULL` |
| `nombre` | `varchar(30)` | No | UNIQUE (nombre) | `NOT NULL` |
| `activo` | `tinyint(1)` | No | — | `NOT NULL DEFAULT '1'` |

**CHECK del DDL:**

- `CONSTRAINT `grados_chk_1` CHECK ((`id` between 1 and 5))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.6 personas

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `nombres` | `varchar(100)` | No | — | `NOT NULL` |
| `apellidos` | `varchar(100)` | No | — | `NOT NULL` |
| `tipo_documento` | `varchar(12)` | No | UNIQUE (tipo_documento, pais_emisor, numero_documento) | `CHARACTER SET ascii COLLATE ascii_bin NOT NULL` |
| `numero_documento` | `varchar(30)` | No | UNIQUE (tipo_documento, pais_emisor, numero_documento) | `CHARACTER SET ascii COLLATE ascii_bin NOT NULL` |
| `pais_emisor` | `char(2)` | No | UNIQUE (tipo_documento, pais_emisor, numero_documento) | `CHARACTER SET ascii COLLATE ascii_bin NOT NULL` |
| `fecha_nacimiento` | `date` | Sí | — | `DEFAULT NULL` |
| `correo` | `varchar(254)` | Sí | — | `DEFAULT NULL` |
| `telefono` | `varchar(25)` | Sí | — | `DEFAULT NULL` |
| `direccion` | `varchar(255)` | Sí | — | `DEFAULT NULL` |
| `creada_en` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

**CHECK del DDL:**

- `CONSTRAINT `ck_nombres` CHECK (((char_length(trim(`nombres`)) > 0) and (char_length(trim(`apellidos`)) > 0)))`
- `CONSTRAINT `ck_tipo_doc` CHECK ((`tipo_documento` in (_utf8mb4'DNI',_utf8mb4'CE',_utf8mb4'PASAPORTE')))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.7 roles

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `codigo` | `varchar(20)` | No | UNIQUE (codigo) | `CHARACTER SET ascii COLLATE ascii_bin NOT NULL` |

**CHECK del DDL:**

- `CONSTRAINT `ck_rol` CHECK ((`codigo` in (_utf8mb4'IT',_utf8mb4'DIRECTOR',_utf8mb4'DOCENTE',_utf8mb4'ESTUDIANTE')))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.8 schema_migrations

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `version` | `int` | No | PK | `NOT NULL` |
| `checksum` | `char(64)` | No | — | `CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL` |
| `aplicada_en` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.9 apoderados

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_persona` | `int` | No | FK personas(id); UNIQUE (id_persona) | `NOT NULL` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.10 institucion

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `tinyint` | No | PK | `NOT NULL` |
| `nombre` | `varchar(150)` | No | — | `NOT NULL DEFAULT 'EduGestión Secundaria'` |
| `codigo_modular` | `varchar(20)` | Sí | — | `DEFAULT NULL` |
| `direccion` | `varchar(250)` | Sí | — | `DEFAULT NULL` |
| `telefono` | `varchar(30)` | Sí | — | `DEFAULT NULL` |
| `correo` | `varchar(254)` | Sí | — | `DEFAULT NULL` |
| `director` | `varchar(150)` | Sí | — | `DEFAULT NULL` |
| `id_anio_activo` | `int` | Sí | FK anios_escolares(id) | `DEFAULT NULL` |

**CHECK del DDL:**

- `CONSTRAINT `institucion_chk_1` CHECK ((`id` = 1))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.11 secciones

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK; UNIQUE (id, id_anio) | `NOT NULL AUTO_INCREMENT` |
| `id_anio` | `int` | No | FK anios_escolares(id); UNIQUE (id_anio, id_grado, nombre); UNIQUE (id, id_anio) | `NOT NULL` |
| `id_grado` | `tinyint` | No | FK grados(id); UNIQUE (id_anio, id_grado, nombre) | `NOT NULL` |
| `id_aula` | `int` | No | FK aulas(id) | `NOT NULL` |
| `nombre` | `varchar(10)` | No | UNIQUE (id_anio, id_grado, nombre) | `NOT NULL` |
| `capacidad` | `smallint` | No | — | `NOT NULL` |
| `activo` | `tinyint(1)` | No | — | `NOT NULL DEFAULT '1'` |

**CHECK del DDL:**

- `CONSTRAINT `secciones_chk_1` CHECK ((`capacidad` between 1 and 200))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.12 trimestres

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_anio` | `int` | No | FK anios_escolares(id); UNIQUE (id_anio, numero) | `NOT NULL` |
| `numero` | `tinyint` | No | UNIQUE (id_anio, numero) | `NOT NULL` |
| `inicio` | `date` | No | — | `NOT NULL` |
| `fin` | `date` | No | — | `NOT NULL` |

**CHECK del DDL:**

- `CONSTRAINT `trimestres_chk_1` CHECK ((`numero` between 1 and 3))`
- `CONSTRAINT `trimestres_chk_2` CHECK ((`inicio` <= `fin`))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.13 usuarios

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_persona` | `int` | Sí | FK personas(id); UNIQUE (id_persona) | `DEFAULT NULL` |
| `id_rol` | `int` | No | FK roles(id) | `NOT NULL` |
| `usuario` | `varchar(40)` | No | UNIQUE (usuario) | `CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL` |
| `credencial_hash` | `varchar(255)` | No | — | `CHARACTER SET ascii COLLATE ascii_bin NOT NULL` |
| `debe_cambiar_clave` | `tinyint(1)` | No | — | `NOT NULL DEFAULT '1'` |
| `activo` | `tinyint(1)` | No | — | `NOT NULL DEFAULT '1'` |
| `auth_version` | `int` | No | — | `NOT NULL DEFAULT '0'` |
| `creado_en` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

**CHECK del DDL:**

- `CONSTRAINT `ck_auth_version` CHECK ((`auth_version` >= 0))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.14 auditoria_eventos

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `bigint` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_actor` | `int` | Sí | FK usuarios(id) | `DEFAULT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |
| `accion` | `varchar(50)` | No | — | `NOT NULL` |
| `entidad` | `varchar(30)` | No | — | `NOT NULL` |
| `entidad_id` | `varchar(64)` | No | — | `NOT NULL` |
| `cambios` | `json` | No | — | `NOT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.15 cierres_anuales

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id_anio` | `int` | No | PK; FK anios_escolares(id) | `NOT NULL` |
| `cerrado` | `tinyint(1)` | No | — | `NOT NULL DEFAULT '0'` |
| `revision` | `int` | No | — | `NOT NULL DEFAULT '1'` |
| `id_actor` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

**CHECK del DDL:**

- `CONSTRAINT `cierres_anuales_chk_1` CHECK ((char_length(trim(`motivo`)) >= 5))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.16 comunicados

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `titulo` | `varchar(180)` | No | — | `NOT NULL` |
| `contenido` | `text` | No | — | `NOT NULL` |
| `fecha` | `date` | No | — | `NOT NULL` |
| `prioridad` | `varchar(12)` | No | — | `NOT NULL` |
| `estado` | `varchar(12)` | No | — | `NOT NULL DEFAULT 'BORRADOR'` |
| `destino` | `varchar(15)` | No | — | `NOT NULL` |
| `id_grado` | `tinyint` | Sí | FK grados(id) | `DEFAULT NULL` |
| `id_seccion` | `int` | Sí | FK secciones(id) | `DEFAULT NULL` |
| `version` | `int` | No | — | `NOT NULL DEFAULT '1'` |
| `id_actor` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `actualizado` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

**CHECK del DDL:**

- `CONSTRAINT `comunicados_chk_1` CHECK ((`prioridad` in (_utf8mb4'NORMAL',_utf8mb4'IMPORTANTE',_utf8mb4'URGENTE')))`
- `CONSTRAINT `comunicados_chk_2` CHECK ((`estado` in (_utf8mb4'BORRADOR',_utf8mb4'PUBLICADO',_utf8mb4'ARCHIVADO')))`
- `CONSTRAINT `comunicados_chk_3` CHECK ((`destino` in (_utf8mb4'INSTITUCION',_utf8mb4'DOCENTES',_utf8mb4'ESTUDIANTES',_utf8mb4'GRADO',_utf8mb4'SECCION')))`
- `CONSTRAINT `comunicados_chk_4` CHECK ((((`destino` = _utf8mb4'GRADO') and (`id_grado` is not null) and (`id_seccion` is null)) or ((`destino` = _utf8mb4'SECCION') and (`id_seccion` is not null) and (`id_grado` is null)) or ((`destino` in (_utf8mb4'INSTITUCION',_utf8mb4'DOCENTES',_utf8mb4'ESTUDIANTES')) and (`id_grado` is null) and (`id_seccion` is null))))`
- `CONSTRAINT `comunicados_chk_5` CHECK ((`version` > 0))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.17 docentes

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_persona` | `int` | No | FK personas(id); UNIQUE (id_persona) | `NOT NULL` |
| `id_usuario` | `int` | No | FK usuarios(id); UNIQUE (id_usuario) | `NOT NULL` |
| `codigo` | `varchar(30)` | No | UNIQUE (codigo) | `CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL` |
| `especialidad` | `varchar(150)` | No | — | `NOT NULL` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.18 estudiantes

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_persona` | `int` | No | FK personas(id); UNIQUE (id_persona) | `NOT NULL` |
| `id_usuario` | `int` | No | FK usuarios(id); UNIQUE (id_usuario) | `NOT NULL` |
| `codigo` | `varchar(30)` | No | UNIQUE (codigo) | `CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.19 ofertas_academicas

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_seccion` | `int` | No | FK secciones(id); UNIQUE (id_seccion, id_curso) | `NOT NULL` |
| `id_curso` | `int` | No | FK cursos(id); UNIQUE (id_seccion, id_curso) | `NOT NULL` |
| `horas_semanales` | `decimal(4,1)` | No | — | `NOT NULL` |
| `activo` | `tinyint(1)` | No | — | `NOT NULL DEFAULT '1'` |

**CHECK del DDL:**

- `CONSTRAINT `ofertas_academicas_chk_1` CHECK (((`horas_semanales` > 0) and (`horas_semanales` <= 40)))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.20 politicas_recuperacion

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `modalidad` | `char(1)` | No | — | `NOT NULL` |
| `id_actor` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

**CHECK del DDL:**

- `CONSTRAINT `politicas_recuperacion_chk_1` CHECK ((`modalidad` in (_utf8mb4'A',_utf8mb4'B',_utf8mb4'C')))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.21 rubricas

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `tareas` | `decimal(5,2)` | No | — | `NOT NULL` |
| `practicas` | `decimal(5,2)` | No | — | `NOT NULL` |
| `examenes` | `decimal(5,2)` | No | — | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |
| `id_actor` | `int` | Sí | FK usuarios(id) | `DEFAULT NULL` |

**CHECK del DDL:**

- `CONSTRAINT `rubricas_chk_1` CHECK (((`tareas` >= 0) and (`practicas` >= 0) and (`examenes` >= 0) and (((`tareas` + `practicas`) + `examenes`) = 100)))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.22 actas

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_oferta` | `int` | No | FK ofertas_academicas(id); UNIQUE (id_oferta, id_trimestre) | `NOT NULL` |
| `id_trimestre` | `int` | No | FK trimestres(id); UNIQUE (id_oferta, id_trimestre) | `NOT NULL` |
| `id_rubrica` | `int` | No | FK rubricas(id) | `NOT NULL` |
| `estado` | `varchar(15)` | No | — | `NOT NULL DEFAULT 'ABIERTO'` |

**CHECK del DDL:**

- `CONSTRAINT `actas_chk_1` CHECK ((`estado` in (_utf8mb4'ABIERTO',_utf8mb4'SOLICITADO',_utf8mb4'CERRADO')))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.23 asignaciones_docentes

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_oferta` | `int` | No | FK ofertas_academicas(id) | `NOT NULL` |
| `id_docente` | `int` | No | FK docentes(id) | `NOT NULL` |
| `inicio` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |
| `fin` | `timestamp(6)` | Sí | — | `NULL DEFAULT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `oferta_vigente` | `int` | Sí | UNIQUE (oferta_vigente) | `GENERATED ALWAYS AS (if((`fin` is null),`id_oferta`,NULL)) STORED` |

**CHECK del DDL:**

- `CONSTRAINT `asignaciones_docentes_chk_1` CHECK (((`fin` is null) or (`fin` >= `inicio`)))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.24 autorizaciones_cupo

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_estudiante` | `int` | No | FK estudiantes(id) | `NOT NULL` |
| `id_seccion` | `int` | No | FK secciones(id) | `NOT NULL` |
| `id_director` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

**CHECK del DDL:**

- `CONSTRAINT `autorizaciones_cupo_chk_1` CHECK ((char_length(trim(`motivo`)) >= 10))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.25 comunicados_versiones

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id_comunicado` | `int` | No | PK compuesta; FK comunicados(id) | `NOT NULL` |
| `version` | `int` | No | PK compuesta | `NOT NULL` |
| `titulo` | `varchar(180)` | No | — | `NOT NULL` |
| `contenido` | `text` | No | — | `NOT NULL` |
| `fecha` | `date` | No | — | `NOT NULL` |
| `prioridad` | `varchar(12)` | No | — | `NOT NULL` |
| `estado` | `varchar(12)` | No | — | `NOT NULL` |
| `destino` | `varchar(15)` | No | — | `NOT NULL` |
| `id_grado` | `tinyint` | Sí | — | `DEFAULT NULL` |
| `id_seccion` | `int` | Sí | — | `DEFAULT NULL` |
| `id_actor` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `registrado` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.26 configuracion_operativa

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `tinyint` | No | PK | `NOT NULL` |
| `id_rubrica` | `int` | No | FK rubricas(id) | `NOT NULL` |
| `id_politica` | `int` | Sí | FK politicas_recuperacion(id) | `DEFAULT NULL` |

**CHECK del DDL:**

- `CONSTRAINT `configuracion_operativa_chk_1` CHECK ((`id` = 1))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.27 estudiante_apoderado

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id_estudiante` | `int` | No | PK compuesta; FK estudiantes(id) | `NOT NULL` |
| `id_apoderado` | `int` | No | PK compuesta; FK apoderados(id) | `NOT NULL` |
| `parentesco` | `varchar(40)` | No | — | `NOT NULL` |
| `activo` | `tinyint(1)` | No | — | `NOT NULL DEFAULT '1'` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.28 tutorias

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_seccion` | `int` | No | FK secciones(id) | `NOT NULL` |
| `id_docente` | `int` | No | FK docentes(id) | `NOT NULL` |
| `inicio` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |
| `fin` | `timestamp(6)` | Sí | — | `NULL DEFAULT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `seccion_vigente` | `int` | Sí | UNIQUE (seccion_vigente) | `GENERATED ALWAYS AS (if((`fin` is null),`id_seccion`,NULL)) STORED` |

**CHECK del DDL:**

- `CONSTRAINT `tutorias_chk_1` CHECK (((`fin` is null) or (`fin` >= `inicio`)))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.29 comunicados_lecturas

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id_comunicado` | `int` | No | PK compuesta; FK comunicados_versiones(id_comunicado, version) compuesta | `NOT NULL` |
| `version` | `int` | No | PK compuesta; FK comunicados_versiones(id_comunicado, version) compuesta | `NOT NULL` |
| `id_usuario` | `int` | No | PK compuesta; FK usuarios(id) | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.30 evaluaciones_academicas

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_acta` | `int` | No | FK actas(id) | `NOT NULL` |
| `categoria` | `varchar(12)` | No | — | `NOT NULL` |
| `titulo` | `varchar(150)` | No | — | `NOT NULL` |
| `descripcion` | `varchar(1000)` | No | — | `NOT NULL` |
| `fecha` | `date` | No | — | `NOT NULL` |

**CHECK del DDL:**

- `CONSTRAINT `evaluaciones_academicas_chk_1` CHECK ((`categoria` in (_utf8mb4'TAREAS',_utf8mb4'PRACTICAS',_utf8mb4'EXAMENES')))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.31 horarios_clase

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_asignacion` | `int` | No | FK asignaciones_docentes(id) | `NOT NULL` |
| `id_aula` | `int` | No | FK aulas(id) | `NOT NULL` |
| `dia` | `tinyint` | No | — | `NOT NULL` |
| `inicio` | `time` | No | — | `NOT NULL` |
| `fin` | `time` | No | — | `NOT NULL` |
| `activo` | `tinyint(1)` | No | — | `NOT NULL DEFAULT '1'` |

**CHECK del DDL:**

- `CONSTRAINT `horarios_clase_chk_1` CHECK ((`dia` between 1 and 7))`
- `CONSTRAINT `horarios_clase_chk_2` CHECK ((`inicio` < `fin`))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.32 matriculas

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK; UNIQUE (id, id_anio) | `NOT NULL AUTO_INCREMENT` |
| `id_estudiante` | `int` | No | FK estudiantes(id); FK estudiante_apoderado(id_estudiante, id_apoderado) compuesta; UNIQUE (id_estudiante, id_anio) | `NOT NULL` |
| `id_anio` | `int` | No | FK anios_escolares(id); UNIQUE (id_estudiante, id_anio); UNIQUE (id, id_anio) | `NOT NULL` |
| `id_apoderado_principal` | `int` | No | FK estudiante_apoderado(id_estudiante, id_apoderado) compuesta | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |
| `estado` | `varchar(15)` | No | — | `NOT NULL DEFAULT 'ACTIVA'` |
| `motivo_estado` | `varchar(500)` | Sí | — | `DEFAULT NULL` |

**CHECK del DDL:**

- `CONSTRAINT `matriculas_chk_1` CHECK ((`estado` in (_utf8mb4'ACTIVA',_utf8mb4'RETIRADA')))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.33 revisiones_actas

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id_acta` | `int` | No | PK; FK actas(id) | `NOT NULL` |
| `pendiente` | `tinyint(1)` | No | — | `NOT NULL DEFAULT '1'` |
| `id_actor` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.34 anulaciones_evaluaciones

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_evaluacion` | `int` | No | FK evaluaciones_academicas(id); UNIQUE (id_evaluacion) | `NOT NULL` |
| `estado` | `varchar(12)` | No | — | `NOT NULL DEFAULT 'PENDIENTE'` |
| `id_solicitante` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `id_director` | `int` | Sí | FK usuarios(id) | `DEFAULT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `resolucion` | `varchar(500)` | Sí | — | `DEFAULT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |
| `resuelta_en` | `timestamp(6)` | Sí | — | `NULL DEFAULT NULL` |

**CHECK del DDL:**

- `CONSTRAINT `anulaciones_evaluaciones_chk_1` CHECK ((`estado` in (_utf8mb4'PENDIENTE',_utf8mb4'APROBADA',_utf8mb4'RECHAZADA')))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.35 eventos_academicos

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `bigint` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_anio` | `int` | No | FK anios_escolares(id) | `NOT NULL` |
| `id_acta` | `int` | Sí | FK actas(id) | `DEFAULT NULL` |
| `id_evaluacion` | `int` | Sí | FK evaluaciones_academicas(id) | `DEFAULT NULL` |
| `id_matricula` | `int` | Sí | FK matriculas(id) | `DEFAULT NULL` |
| `accion` | `varchar(40)` | No | — | `NOT NULL` |
| `id_actor` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

**CHECK del DDL:**

- `CONSTRAINT `eventos_academicos_chk_1` CHECK ((char_length(trim(`motivo`)) >= 5))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.36 historial_secciones

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_matricula` | `int` | No | FK matriculas(id, id_anio) compuesta | `NOT NULL` |
| `id_anio` | `int` | No | FK matriculas(id, id_anio) compuesta; FK secciones(id, id_anio) compuesta | `NOT NULL` |
| `id_seccion` | `int` | No | FK secciones(id, id_anio) compuesta | `NOT NULL` |
| `inicio` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |
| `fin` | `timestamp(6)` | Sí | — | `NULL DEFAULT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `id_actor` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `id_autorizacion_cupo` | `int` | Sí | FK autorizaciones_cupo(id) | `DEFAULT NULL` |
| `matricula_vigente` | `int` | Sí | UNIQUE (matricula_vigente) | `GENERATED ALWAYS AS (if((`fin` is null),`id_matricula`,NULL)) STORED` |

**CHECK del DDL:**

- `CONSTRAINT `historial_secciones_chk_1` CHECK (((`fin` is null) or (`fin` >= `inicio`)))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.37 notas_academicas

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_evaluacion` | `int` | No | FK evaluaciones_academicas(id); UNIQUE (id_evaluacion, id_matricula) | `NOT NULL` |
| `id_matricula` | `int` | No | FK matriculas(id); UNIQUE (id_evaluacion, id_matricula) | `NOT NULL` |
| `nota` | `decimal(4,2)` | Sí | — | `DEFAULT NULL` |
| `publicada` | `tinyint(1)` | No | — | `NOT NULL DEFAULT '0'` |

**CHECK del DDL:**

- `CONSTRAINT `notas_academicas_chk_1` CHECK (((`nota` is null) or (`nota` between 0 and 20)))`
- `CONSTRAINT `notas_academicas_chk_2` CHECK (((`publicada` = 0) or (`nota` is not null)))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.38 resultados_anuales

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_matricula` | `int` | No | FK matriculas(id); UNIQUE (id_matricula, id_curso) | `NOT NULL` |
| `id_curso` | `int` | No | FK cursos(id); UNIQUE (id_matricula, id_curso) | `NOT NULL` |
| `promedio` | `decimal(4,2)` | No | — | `NOT NULL` |
| `oficial_original` | `tinyint` | No | — | `NOT NULL` |
| `definitiva` | `tinyint` | No | — | `NOT NULL` |
| `revision` | `int` | No | — | `NOT NULL DEFAULT '1'` |

**CHECK del DDL:**

- `CONSTRAINT `resultados_anuales_chk_1` CHECK ((`oficial_original` between 0 and 20))`
- `CONSTRAINT `resultados_anuales_chk_2` CHECK ((`definitiva` between 0 and 20))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.39 resultados_trimestrales

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_acta` | `int` | No | FK actas(id); UNIQUE (id_acta, id_matricula) | `NOT NULL` |
| `id_matricula` | `int` | No | FK matriculas(id); UNIQUE (id_acta, id_matricula) | `NOT NULL` |
| `promedio_calculado` | `decimal(24,16)` | No | — | `NOT NULL` |
| `promedio_visible` | `decimal(4,2)` | No | — | `NOT NULL` |
| `oficial` | `tinyint` | No | — | `NOT NULL` |
| `revision` | `int` | No | — | `NOT NULL DEFAULT '1'` |

**CHECK del DDL:**

- `CONSTRAINT `resultados_trimestrales_chk_1` CHECK ((`oficial` between 0 and 20))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.40 sesiones_asistencia

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_horario` | `int` | No | FK horarios_clase(id); UNIQUE (id_horario, fecha) | `NOT NULL` |
| `fecha` | `date` | No | UNIQUE (id_horario, fecha) | `NOT NULL` |
| `id_trimestre` | `int` | No | FK trimestres(id) | `NOT NULL` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.41 anuales_historial

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `bigint` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_anual` | `int` | No | FK resultados_anuales(id) | `NOT NULL` |
| `promedio` | `decimal(4,2)` | No | — | `NOT NULL` |
| `original` | `tinyint` | No | — | `NOT NULL` |
| `definitiva` | `tinyint` | No | — | `NOT NULL` |
| `id_actor` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.42 asistencias_clase

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_sesion` | `int` | No | FK sesiones_asistencia(id); UNIQUE (id_sesion, id_matricula) | `NOT NULL` |
| `id_matricula` | `int` | No | FK matriculas(id); UNIQUE (id_sesion, id_matricula) | `NOT NULL` |
| `estado` | `varchar(12)` | No | — | `NOT NULL DEFAULT 'PENDIENTE'` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL DEFAULT ''` |

**CHECK del DDL:**

- `CONSTRAINT `asistencias_clase_chk_1` CHECK ((`estado` in (_utf8mb4'PRESENTE',_utf8mb4'TARDANZA',_utf8mb4'AUSENTE',_utf8mb4'JUSTIFICADO',_utf8mb4'PENDIENTE')))`
- `CONSTRAINT `asistencias_clase_chk_2` CHECK (((`estado` <> _utf8mb4'JUSTIFICADO') or (char_length(trim(`motivo`)) >= 5)))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.43 notas_historial

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `bigint` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_nota` | `int` | No | FK notas_academicas(id) | `NOT NULL` |
| `anterior` | `decimal(4,2)` | Sí | — | `DEFAULT NULL` |
| `nueva` | `decimal(4,2)` | Sí | — | `DEFAULT NULL` |
| `publicada_anterior` | `tinyint(1)` | No | — | `NOT NULL` |
| `publicada_nueva` | `tinyint(1)` | No | — | `NOT NULL` |
| `id_actor` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.44 recuperaciones_anuales

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_anual` | `int` | No | FK resultados_anuales(id); UNIQUE (id_anual) | `NOT NULL` |
| `id_politica` | `int` | No | FK politicas_recuperacion(id) | `NOT NULL` |
| `limite` | `date` | No | — | `NOT NULL` |
| `nota` | `decimal(4,2)` | Sí | — | `DEFAULT NULL` |
| `propuesta` | `tinyint` | Sí | — | `DEFAULT NULL` |
| `estado` | `varchar(20)` | No | — | `NOT NULL DEFAULT 'AUTORIZADA'` |
| `id_director` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `id_docente` | `int` | Sí | FK usuarios(id) | `DEFAULT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `resolucion` | `varchar(500)` | Sí | — | `DEFAULT NULL` |

**CHECK del DDL:**

- `CONSTRAINT `recuperaciones_anuales_chk_1` CHECK (((`nota` is null) or (`nota` between 0 and 20)))`
- `CONSTRAINT `recuperaciones_anuales_chk_2` CHECK (((`propuesta` is null) or (`propuesta` between 0 and 20)))`
- `CONSTRAINT `recuperaciones_anuales_chk_3` CHECK ((`estado` in (_utf8mb4'AUTORIZADA',_utf8mb4'PRESENTADA',_utf8mb4'APROBADA',_utf8mb4'RECHAZADA',_utf8mb4'REVISION')))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.45 resultados_historial

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `bigint` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_resultado` | `int` | No | FK resultados_trimestrales(id) | `NOT NULL` |
| `calculado` | `decimal(24,16)` | No | — | `NOT NULL` |
| `visible` | `decimal(4,2)` | No | — | `NOT NULL` |
| `oficial` | `tinyint` | No | — | `NOT NULL` |
| `id_actor` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.46 solicitudes_academicas

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `int` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `tipo` | `varchar(12)` | No | — | `NOT NULL` |
| `id_acta` | `int` | No | FK actas(id) | `NOT NULL` |
| `id_nota` | `int` | Sí | FK notas_academicas(id) | `DEFAULT NULL` |
| `anterior` | `decimal(4,2)` | Sí | — | `DEFAULT NULL` |
| `propuesta` | `decimal(4,2)` | Sí | — | `DEFAULT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `estado` | `varchar(15)` | No | — | `NOT NULL DEFAULT 'PENDIENTE'` |
| `id_solicitante` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `id_resolutor` | `int` | Sí | FK usuarios(id) | `DEFAULT NULL` |
| `resolucion` | `varchar(500)` | Sí | — | `DEFAULT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |
| `resuelta_en` | `timestamp(6)` | Sí | — | `NULL DEFAULT NULL` |
| `cierre_pendiente` | `int` | Sí | UNIQUE (cierre_pendiente) | `GENERATED ALWAYS AS (if(((`tipo` = _utf8mb4'CIERRE') and (`estado` = _utf8mb4'PENDIENTE')),`id_acta`,NULL)) STORED` |
| `nota_pendiente` | `int` | Sí | UNIQUE (nota_pendiente) | `GENERATED ALWAYS AS (if(((`tipo` = _utf8mb4'CORRECCION') and (`estado` = _utf8mb4'PENDIENTE')),`id_nota`,NULL)) STORED` |

**CHECK del DDL:**

- `CONSTRAINT `solicitudes_academicas_chk_1` CHECK ((`tipo` in (_utf8mb4'CIERRE',_utf8mb4'CORRECCION')))`
- `CONSTRAINT `solicitudes_academicas_chk_2` CHECK ((`estado` in (_utf8mb4'PENDIENTE',_utf8mb4'APROBADA',_utf8mb4'RECHAZADA',_utf8mb4'RETIRADA')))`
- `CONSTRAINT `solicitudes_academicas_chk_3` CHECK (((`tipo` = _utf8mb4'CIERRE') or ((`id_nota` is not null) and (`anterior` between 0 and 20) and (`propuesta` between 0 and 20))))`

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.47 asistencias_historial

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `bigint` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_asistencia` | `int` | No | FK asistencias_clase(id) | `NOT NULL` |
| `anterior` | `varchar(12)` | No | — | `NOT NULL` |
| `nueva` | `varchar(12)` | No | — | `NOT NULL` |
| `motivo_anterior` | `varchar(500)` | No | — | `NOT NULL` |
| `motivo_nuevo` | `varchar(500)` | No | — | `NOT NULL` |
| `id_actor` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.

## 1.48 recuperaciones_historial

| Campo | Tipo SQL | NULL | Clave / referencia | Atributos físicos restantes |
|---|---|---|---|---|
| `id` | `bigint` | No | PK | `NOT NULL AUTO_INCREMENT` |
| `id_recuperacion` | `int` | No | FK recuperaciones_anuales(id) | `NOT NULL` |
| `nota` | `decimal(4,2)` | Sí | — | `DEFAULT NULL` |
| `propuesta` | `tinyint` | Sí | — | `DEFAULT NULL` |
| `estado` | `varchar(20)` | No | — | `NOT NULL` |
| `limite` | `date` | No | — | `NOT NULL` |
| `id_actor` | `int` | No | FK usuarios(id) | `NOT NULL` |
| `motivo` | `varchar(500)` | No | — | `NOT NULL` |
| `fecha` | `timestamp(6)` | No | — | `NOT NULL DEFAULT CURRENT_TIMESTAMP(6)` |

*Fuente.* Elaboración documental a partir del DDL consolidado del proyecto; sin registros de usuarios.
