# Imagen oficial de PostgreSQL
FROM postgres:15

# Scripts DDL y DML que se ejecutan al crear la base de datos
COPY DDL_Calendario.sql /docker-entrypoint-initdb.d/01_DDL_Calendario.sql
COPY DML_Calendario.sql /docker-entrypoint-initdb.d/02_DML_Calendario.sql
