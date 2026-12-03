#!/bin/bash
# Se ejecuta una sola vez, al crear la base de datos: carga las tablas y los
# datos de ejemplo con el usuario de la aplicación.
set -e
echo "exit" | sqlplus -s "${APP_USER}/${APP_USER_PASSWORD}@//localhost/FREEPDB1" @/opt/taskflow/taskflow_oracle.sql
