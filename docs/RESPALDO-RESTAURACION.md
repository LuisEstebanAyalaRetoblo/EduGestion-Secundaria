# Respaldo y restauración

Operación de administrador local, nunca desde rutas públicas. No almacenar copias dentro del repositorio. Mantener carpeta privada (700 en macOS o ACL equivalente en Windows) y archivos 600; contienen datos personales y hashes. No enviar copias por chat ni subirlas a GitHub.

1. Coordinar una ventana sin escrituras ni cambios DDL. Registrar versión/checksum de schema_migrations, tablas y conteos, sin valores personales.
2. Verificar MySQL correcto, enlace local y TLS. Ejecutar mysqldump con root interactivo (`-p`, sin valor), single-transaction y quick; incluir rutinas/eventos/triggers si existen y desactivar GTID exportado cuando corresponda. No utilizar `--databases` ni instrucciones DROP para una copia que se restaurará en otro nombre.

```sh
umask 077
mysqldump --protocol=TCP -h 127.0.0.1 --ssl-mode=VERIFY_CA --ssl-ca=/ruta/privada/ca.pem -u root -p --single-transaction --quick --routines --events --triggers --no-tablespaces --set-gtid-purged=OFF --skip-add-drop-table educagestion > /ruta/privada/respaldo.sql
shasum -a 256 /ruta/privada/respaldo.sql
```

PowerShell: evitar redirección que recodifique el volcado; usar `--result-file=C:/ruta/privada/respaldo.sql` de mysqldump y `Get-FileHash -Algorithm SHA256`. No se ha probado Windows.

3. Crear mediante sesión administrativa una base de restauración nueva y con nombre inequívoco, nunca reemplazar educagestion. Mantener utf8mb4/collation del origen. Restaurar el archivo mediante cliente MySQL local; `SOURCE /ruta/privada/respaldo.sql` evita exponer datos en chat. No poner la contraseña en argumentos.
4. Comparar todas las tablas, conteos y CHECKSUM TABLE del origen y copia en ventana estable; comparar checksums de migraciones y relaciones. Conservar recibo de verificación y SHA-256 del archivo. Un volcado sin restauración verificada no se declara suficiente.
5. Solo entonces aplicar migración versionada. Comprobar checksum de tablas anteriores antes/después y privilegios mínimos. Ante fallo DDL parcial, detenerse y revisar; no borrar objetos ni restaurar encima automáticamente.
6. Mantener la copia de restauración aislada sin usuarios de aplicación ni exposición. Su eliminación posterior requiere decisión explícita del responsable. La recuperación real de producción debe planificarse por separado, con autorización y sin sobrescritura improvisada.

En Fase 04 se respaldaron/restauraron 44 tablas antes de V005; el recibo institucional posterior confirmó 48 tablas y las 43 tablas previas de datos idénticas, excluyendo schema_migrations por su nueva versión. No se repitió un respaldo ya verificado dentro de esa secuencia.

### Factores IT externos al SQL
El respaldo SQL no incluye TOTP. Respaldar de forma consistente y privada todo `~/.config/edugestion/mfa/` (clave maestra y archivos cifrados juntos), conservando propietario y permisos 0700/0600. Nunca incorporarlo a Git ni al paquete público. Restaurar sin acceso remoto activo: restaurar un estado anterior puede retroceder el último paso consumido; esperar al menos dos intervalos TOTP y revalidar el acceso antes de publicar. Si se pierde la clave maestra, no generar otra sobre factores existentes: usar revisión administrativa local y recuperación controlada. No se ha ejecutado este procedimiento en esta intervención.
