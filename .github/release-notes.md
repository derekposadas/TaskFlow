## Descargas

| Archivo | Para quién |
|---|---|
| **TaskFlow-windows.zip** | Windows. Descomprime y abre `TaskFlow.exe`. Lleva su propio Java, no hace falta instalar nada. |
| **TaskFlow.jar** | Cualquier sistema con Java 17 o superior: `java -jar TaskFlow.jar` |

Necesitas una base de datos Oracle con el script `sql/taskflow_oracle.sql`. La forma más rápida es `docker compose up -d` desde el repositorio. Los datos de conexión se configuran en `taskflow.properties` (hay un ejemplo en el repositorio).
