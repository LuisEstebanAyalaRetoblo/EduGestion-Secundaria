#!/usr/bin/env python3
"""Diagramas de código compilado y módulos de metadatos exportados; sin acceso a datos."""
from pathlib import Path
import os,re,subprocess
root=Path(__file__).resolve().parents[1];out=root/'docs/diagramas';out.mkdir(parents=True,exist_ok=True)
compiled=max((root/'.dev-build').glob('war-*/classes'),key=lambda p:p.stat().st_mtime)
jdk=Path(os.environ.get('JAVA8_HOME',os.environ.get('JAVA_HOME','/Library/Java/JavaVirtualMachines/zulu-8.jdk/Contents/Home')))
classes={}
for p in (root/'src/java').rglob('*.java'):
 s=p.read_text();pkg=re.search(r'package\s+([\w.]+)\s*;',s)
 if pkg:classes[pkg[1]+'.'+p.stem]=p
uml=['@startuml','hide empty members','skinparam classAttributeIconSize 0','title EduGestión V1.0 — firmas reales del código compilado']
for name,p in sorted(classes.items()):
 result=subprocess.run([str(jdk/'bin/javap'),'-p','-classpath',str(compiled),name],capture_output=True,text=True)
 if result.returncode:raise RuntimeError('Clase no compilada: '+name)
 alias=name.replace('.','_');uml.append('class "'+name+'" as '+alias+' {')
 for line in result.stdout.splitlines():
  line=line.strip()
  if not line.endswith(';') or line.startswith(('Compiled','static {}')):continue
  line=re.sub(r'\s+throws\s+.*;',';',line).replace('java.lang.','').replace('java.util.','')
  uml.append('  '+line[:-1])
 uml.append('}')
 for line in result.stdout.splitlines():
  if '(' not in line:
   for other in classes:
    if other!=name and re.search(r'\b'+re.escape(other)+r'\b',line):uml.append(alias+' --> '+other.replace('.','_')+' : atributo')
uml.append('@enduml');(out/'diagrama-clases.puml').write_text('\n'.join(uml)+'\n')
identity={'roles','personas','usuarios','estudiantes','docentes','auth_intentos','auditoria_eventos','schema_migrations'}
admin=set(re.findall(r'CREATE TABLE (\w+)',(root/'db/migrations/V002__academico.sql').read_text())) if (root/'db/migrations/V002__academico.sql').exists() else set()
if not admin:
 migration=next((root/'db/migrations').glob('V002*'));admin=set(re.findall(r'CREATE TABLE (\w+)',migration.read_text()))
portal={'institucion','comunicados','comunicados_versiones','comunicados_lecturas'}
sql=(out/'esquema-bd.sql').read_text();tables=re.findall(r'^CREATE TABLE `(\w+)`',sql,re.M)
modules={'identidad':identity,'administracion_academica':admin,'operaciones_academicas':set(tables)-identity-admin-portal,'integracion_institucional':portal}
m=['flowchart LR']
if "'IT'" in sql:m.append('  %% V006: IT amplía roles en identidad; no añade tablas ni relaciones ficticias.')
for module,items in modules.items():
 m.append('  subgraph '+module)
 for table in sorted(items):m.append('    '+table+'["'+table+'"]')
 m.append('  end')
for table,ddl in re.findall(r'CREATE TABLE `(\w+)` (.*?);\n',sql,re.S):
 for cols,parent,parentcols in re.findall(r'FOREIGN KEY \((.*?)\) REFERENCES `(\w+)` \((.*?)\)',ddl):m.append('  '+table+' -->|"'+cols.replace('`','')+'"| '+parent)
(out/'modelo-er-modular.mmd').write_text('\n'.join(m)+'\n')
(out/'MAPA-MODULOS.md').write_text('# Módulos reales del esquema\n\n'+''.join('## '+k+'\n\n'+', '.join(sorted(v))+'\n\n' for k,v in modules.items())+'El ER completo contiene atributos, PK/FK/UK y nulabilidad. DBML y esquema-bd.sql conservan tipos, índices, CHECK, columnas generadas y acciones FK reales. Las reglas temporales y de autorización son transaccionales, no cardinalidades adicionales inventadas.\n')
print('Clases reales:',len(classes),'tablas:',len(tables))

# Orden topológico del DDL exportado y restricciones completas como comentarios del ER.
parts={name:ddl for ddl,name in re.findall(r"(CREATE TABLE `([^`]+)`.*?);\n",sql,re.S)}
ordered=[];remaining=dict(parts)
while remaining:
 ready=[name for name,ddl in remaining.items() if set(re.findall(r"REFERENCES `([^`]+)`",ddl))-{name}<=set(ordered)]
 if not ready:raise RuntimeError('Ciclo real de FK: revisar orden DDL sin inventar dependencias')
 for name in sorted(ready):ordered.append(name);remaining.pop(name)
(out/'esquema-bd.sql').write_text('-- Solo estructura, sin datos ni cuentas. Orden FK verificado. Instalar con migraciones versionadas.\n\n'+'\n\n'.join(parts[name]+';' for name in ordered)+'\n')
er=(out/'modelo-er-completo.mmd').read_text().split('\n%% Restricciones reales adicionales')[0]
er+='\n%% Restricciones reales adicionales (SQL autoritativo, sin datos):\n'+'\n'.join('%% '+line for name in ordered for line in parts[name].splitlines() if any(key in line for key in ['CHECK','UNIQUE','PRIMARY KEY','FOREIGN KEY','GENERATED','KEY `']))+'\n'
(out/'modelo-er-completo.mmd').write_text(er)
