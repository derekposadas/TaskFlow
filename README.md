# TaskFlow — Gestor de tareas y proyectos

[![CI](https://github.com/derekposadas/TaskFlow/actions/workflows/ci.yml/badge.svg)](https://github.com/derekposadas/TaskFlow/actions/workflows/ci.yml)

Aplicación de escritorio para gestionar proyectos, tareas y equipos de trabajo, hecha en **Java + Swing** con **Oracle Database** y arquitectura **MVC + DAO**.

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Oracle](https://img.shields.io/badge/Oracle_DB-XE_·_Free-red?logo=oracle)
![Swing](https://img.shields.io/badge/UI-Swing_+_FlatLaf-blue)
![Maven](https://img.shields.io/badge/Build-Maven-c71a36?logo=apachemaven)
![Tests](https://img.shields.io/badge/Tests-JUnit_5_·_Testcontainers-25a162)

![Panel de inicio](docs/capturas/inicio.png)

## Funcionalidades

| Módulo | Qué permite |
|---|---|
| **Inicio** | Tareas pendientes, en progreso y vencidas, proyectos activos, progreso global y las tareas que vencen en los próximos 7 días |
| **Tareas** | Crear, editar, eliminar, cambiar de estado, asignar a un usuario, poner fecha límite, filtrar por estado y buscar. Las vencidas se marcan en rojo y la lista muestra primero lo urgente |
| **Proyectos** | Crear, editar, eliminar (con sus tareas), asignar equipo y buscar |
| **Equipos** | Crear, editar, eliminar, añadir y quitar miembros |
| **Usuarios** | Crear, editar, eliminar y buscar por nombre o email |

| Tareas | Nueva tarea |
|---|---|
| ![Tareas](docs/capturas/tareas.png) | ![Nueva tarea](docs/capturas/nueva_tarea.png) |

## Descargar y ejecutar

En [Releases](https://github.com/derekposadas/TaskFlow/releases/latest) hay dos opciones:

- **TaskFlow-windows.zip**: descomprime y abre `TaskFlow.exe`. Lleva su propio Java, no hace falta instalar nada.
- **TaskFlow.jar**: para cualquier sistema con Java 17 o superior (`java -jar TaskFlow.jar`).

La aplicación necesita una base de datos Oracle (siguiente apartado). Si no puede conectarse, explica el motivo y permite reintentar.

## Base de datos

### Opción A: Docker (la más rápida)

```bash
docker compose up -d
```

Arranca Oracle Database Free y carga las tablas y los datos de ejemplo (la primera vez tarda uno o dos minutos). Después copia la configuración de ejemplo, que ya apunta a esa base de datos:

```bash
cp taskflow.properties.example taskflow.properties
```

### Opción B: Oracle XE instalado

Con un usuario administrador, crea el usuario de la aplicación:

```sql
CREATE USER TASKFLOW IDENTIFIED BY 1234;
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, CREATE TRIGGER TO TASKFLOW;
ALTER USER TASKFLOW QUOTA UNLIMITED ON USERS;
```

Conéctate como `TASKFLOW` y ejecuta el script ([`sql/taskflow_oracle.sql`](sql/taskflow_oracle.sql)) en SQL Developer (F5) o en SQL*Plus:

```bash
sqlplus TASKFLOW/1234@localhost:1521/XEPDB1 @sql/taskflow_oracle.sql
```

### Configurar la conexión

TaskFlow busca los datos de conexión en este orden:

1. Variables de entorno `TASKFLOW_DB_URL`, `TASKFLOW_DB_USER` y `TASKFLOW_DB_PASSWORD`.
2. El archivo `taskflow.properties` de la carpeta desde la que se lanza o de `~/.taskflow/`.
3. Si no hay nada, `jdbc:oracle:thin:@//localhost:1521/XEPDB1` con `TASKFLOW` / `1234`.

```properties
db.url=jdbc:oracle:thin:@//localhost:1521/XEPDB1
db.user=TASKFLOW
db.password=1234
```

`taskflow.properties` está en `.gitignore` para que las contraseñas no acaben en el repositorio.

## Desarrollo

Necesitas **JDK 17+** y **Maven** (o un IDE que abra proyectos Maven: IntelliJ, NetBeans, Eclipse o VS Code).

| Comando | Qué hace |
|---|---|
| `mvn compile exec:java` | Arranca la aplicación (o ejecuta `App` desde el IDE) |
| `mvn test` | Pasa los tests |
| `mvn package` | Genera `target/TaskFlow.jar` con todas las dependencias |

### Tests

- **Unitarios**: reglas de los controladores (campos obligatorios, longitudes, emails, estados, fechas límite), formato de fechas, tareas vencidas y configuración. Usan DAO falsos, sin base de datos.
- **Integración**: los DAO contra un **Oracle real** que [Testcontainers](https://testcontainers.com) arranca en Docker, con el mismo script SQL del proyecto. Comprueban las consultas, los borrados en transacción y los mensajes de error. Si Docker no está disponible, se saltan.

GitHub Actions los ejecuta en cada push.

## Arquitectura

```
Vista (Swing)       Controlador            DAO (JDBC)
─────────────       ───────────            ──────────
DashboardPanel  →  ResumenController  →  EstadisticasDAO
UsuariosPanel   →  UsuarioController  →  UsuarioDAO
ProyectosPanel  →  ProyectoController →  ProyectoDAO   →  Oracle
TareasPanel     →  TareaController    →  TareaDAO
EquiposPanel    →  EquipoController   →  EquipoDAO
```

- **Modelo** (`model/`): clases de datos (`Usuario`, `Proyecto`, `Tarea`, `Equipo`, `Resumen`).
- **Vista** (`view/`): paneles y formularios Swing con [FlatLaf](https://www.formdev.com/flatlaf/). No acceden a la base de datos.
- **Controlador** (`controller/`): valida los datos y aplica las reglas (por ejemplo, una tarea nueva no puede vencer en el pasado).
- **DAO** (`dao/`): consultas SQL con `PreparedStatement`. `BaseDAO` reúne las consultas, las transacciones y la traducción de los errores de Oracle a mensajes claros (email repetido, registro relacionado, texto demasiado largo...).
- **Conexión** (`database/`): Singleton JDBC configurable que se reconecta si la conexión se cae.

Los errores llegan a la vista como `TaskFlowException` con un mensaje para el usuario, en lugar de quedarse en la consola.

## Estructura

```
TaskFlow/
├── src/main/java/com/derekposadas/taskflow/
│   ├── App.java        Punto de entrada
│   ├── model/  view/  controller/  dao/  database/  utils/
├── src/test/java/      Tests unitarios y de integración
├── sql/                Script de Oracle: tablas, secuencias, triggers y datos de ejemplo
├── docker/             Carga del script al crear la base de datos en Docker
├── docker-compose.yml  Oracle Database Free listo para usar
├── taskflow.properties.example
└── pom.xml
```

## Problemas frecuentes

**No se puede conectar con la base de datos.** El mensaje indica la URL y el usuario que se han usado. Comprueba que Oracle está arrancado (en Windows, el servicio `OracleServiceXE`; con Docker, `docker compose ps`) y que `taskflow.properties` tiene los datos correctos.

**`ORA-01017`**: usuario o contraseña incorrectos en `taskflow.properties`.

**`ORA-12514` / `ORA-12505`**: el nombre del servicio de la URL no es correcto. En Oracle XE suele ser `XEPDB1`; con Docker, `FREEPDB1`.

**Las tablas aparecen vacías**: vuelve a ejecutar `sql/taskflow_oracle.sql`.

## Licencia

[MIT](LICENSE)

## Autor

**Derek Posadas Saucedo** · [Portfolio](https://derekposadas.github.io) · [GitHub](https://github.com/derekposadas)
