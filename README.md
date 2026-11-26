# Examen final - Arquitectura de Software II

Orquestación con Docker Compose de una solución de dos microservicios que se comunican entre sí: **API Festivos** (Express + MongoDB) y **API Calendario laboral** (Spring Boot + PostgreSQL).

**Integrantes:** Camilo Ospina Hernández · Luis David Orozco Moreno
**Docente:** Fray León Osorio Rivera · ITM · Noviembre de 2026

Esta rama (`examen-final`) contiene solo la entrega del examen final y es independiente de `main`, donde están los seguimientos anteriores.

## Contenido

1. [Qué hace la solución](#qué-hace-la-solución)
2. [Arquitectura](#arquitectura)
3. [Estructura del repositorio](#estructura-del-repositorio)
4. [Microservicio 1: API Festivos](#microservicio-1-api-festivos)
5. [Microservicio 2: API Calendario](#microservicio-2-api-calendario)
6. [Orquestación con Docker Compose](#orquestación-con-docker-compose)
7. [Ejecución](#ejecución)
8. [Pruebas](#pruebas)
9. [Evidencias](#evidencias)
10. [Decisiones de diseño](#decisiones-de-diseño)
11. [Solución de problemas](#solución-de-problemas)

## Qué hace la solución

- La **API Festivos** calcula los días festivos de Colombia para cualquier año, a partir de reglas guardadas en MongoDB (fijos, Ley Emiliani y basados en la Pascua). También permite verificar si una fecha es festiva y administrar las reglas (CRUD).
- La **API Calendario** genera el calendario laboral de un año completo: le pide a la API Festivos los festivos de ese año y clasifica cada uno de los 365 (o 366) días como **Día laboral**, **Fin de Semana** o **Día festivo**. El resultado queda guardado en PostgreSQL.

Los cuatro componentes (dos APIs y dos bases de datos) corren en contenedores y se levantan con un solo comando.

## Arquitectura

```mermaid
flowchart LR
    C[Cliente / Navegador / Swagger] -->|localhost:3000| AF[API Festivos<br/>Express + Node 22<br/>dockerapifestivos]
    C -->|localhost:8090| AC[API Calendario<br/>Spring Boot 3 - Onion<br/>dockerapicalendario]
    AC -->|HTTP interno<br/>GET /api/festivos/obtener/año| AF
    AF --> M[(MongoDB 7<br/>dockerbdfestivos)]
    AC --> P[(PostgreSQL 15<br/>dockerbdcalendario)]
    subgraph redfestivos [Red de contenedores: redfestivos]
        AF
        AC
        M
        P
    end
```

| Servicio | Contenedor | Tecnología | Puerto en el equipo | Puerto interno |
|---|---|---|---|---|
| Base de datos de festivos | dockerbdfestivos | MongoDB 7 | 27018 | 27017 |
| API Festivos | dockerapifestivos | Node 22 + Express 4 | 3000 | 3030 |
| Base de datos del calendario | dockerbdcalendario | PostgreSQL 15 | 5433 | 5432 |
| API Calendario | dockerapicalendario | Java 17 + Spring Boot 3.3 | 8090 | 8080 |

Los puertos del equipo (27018, 5433) se cambiaron frente a los estándar para no chocar con un MongoDB o PostgreSQL que ya esté instalado localmente.

Dentro de la red `redfestivos` los contenedores se encuentran por su nombre. Por eso la API Calendario llama a la API Festivos en `http://dockerapifestivos:3030` y no en `localhost`: dentro de un contenedor, `localhost` es el propio contenedor.

## Estructura del repositorio

```text
├── docker-compose.yml        # Orquestación de los 4 contenedores
├── documentacion/            # Documento de evidencias (Word y PDF)
├── evidencias/               # Capturas de la ejecución y las pruebas
├── bd-festivos/
│   └── iniciarBDFestivos.js  # Crea y llena festivos_db la primera vez que arranca MongoDB
├── api-festivos/             # Microservicio 1 (Express)
│   ├── Dockerfile
│   ├── app.js                # Punto de entrada
│   ├── configuracion/        # Conexión a MongoDB y Swagger
│   ├── rutas/                # Endpoints y validadores asociados
│   ├── validadores/          # Middlewares de validación (antes del controlador)
│   ├── controladores/        # Orquestan la respuesta HTTP
│   ├── servicios/            # Cálculo de fechas (Pascua, Ley Emiliani)
│   ├── modelos/              # Acceso a MongoDB (repositorio)
│   └── scripts/seed.js       # Carga de datos para ejecución local sin Docker
├── bd-calendario/
│   ├── Dockerfile            # Imagen de PostgreSQL con los scripts incluidos
│   ├── DDL_Calendario.sql    # Tablas Tipo y Calendario
│   └── DML_Calendario.sql    # Catálogo de tipos de día
└── api-calendario/           # Microservicio 2 (Spring Boot multimódulo, arquitectura Onion)
    ├── Dockerfile            # Compilación en dos etapas (Maven -> JRE)
    ├── dominio/              # Entidades puras (Tipo, Calendario) y FestivoDto
    ├── core/                 # Interfaces: servicios, repositorios e integración externa
    ├── aplicacion/           # Lógica de negocio: clasificación de los días del año
    ├── infraestructura/      # JPA, repositorios, mapeadores y cliente HTTP de Festivos
    └── presentacion/         # Controladores REST, Swagger, configuración y main
```

## Microservicio 1: API Festivos

Es la API entregada en el tercer seguimiento. Para el examen final tiene dos cambios:

| | Tercer seguimiento | Examen final |
|---|---|---|
| Base de datos | MongoDB Atlas, o un Mongo local llenado con `npm run seed` | Contenedor `dockerbdfestivos`, que se llena solo al arrancar con `bd-festivos/iniciarBDFestivos.js` |
| Swagger | URL fija `localhost:3000` | URL relativa, para que funcione dentro de Docker |

El resto (rutas, validadores, controladores, cálculo de fechas y CRUD) es igual.

### Reglas de festivos

La colección `tipos` de `festivos_db` guarda 4 tipos de regla, cada uno con su lista de festivos:

| Tipo | Regla | Festivos |
|---|---|---|
| 1. Fijo | La fecha no se mueve | Año Nuevo, Día del Trabajo, Independencia, Batalla de Boyacá, Inmaculada Concepción, Navidad |
| 2. Ley de Puente festivo | Se traslada al siguiente lunes | Santos Reyes, San José, San Pedro y San Pablo, Asunción, Día de la Raza, Todos los Santos, Independencia de Cartagena |
| 3. Basado en Pascua | Domingo de Pascua + N días, sin traslado | Jueves Santo (-3), Viernes Santo (-2), Domingo de Pascua (0) |
| 4. Pascua + Puente | Domingo de Pascua + N días, trasladado al siguiente lunes | Ascensión (+40), Corpus Christi (+61), Sagrado Corazón (+68) |

El Domingo de Pascua se obtiene con la fórmula dada por el docente: se calcula el Domingo de Ramos a partir de los residuos del año entre 19, 4 y 7, y se le suman 7 días (`servicios/calculoFechas.servicio.js`).

Las fechas no se guardan: cada consulta las calcula para el año pedido. Así la misma base sirve para cualquier año.

### Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/festivos/verificar/{anio}/{mes}/{dia}` | Responde `Es Festivo`, `No es festivo` o `Fecha No valida` |
| GET | `/api/festivos/obtener/{anio}` | Lista de festivos del año `[{ "festivo", "fecha" }]`, ordenada. Es la que consume la API Calendario |
| POST | `/api/festivos/agregar` | Agrega un festivo a un tipo. Cuerpo: `{ "idTipo", "festivo": { "nombre", "dia", "mes" } }` (tipos 1 y 2) o `{ "idTipo", "festivo": { "nombre", "diasPascua" } }` (tipos 3 y 4) |
| PUT | `/api/festivos/modificar` | Modifica un festivo. Cuerpo: `{ "idTipo", "nombreActual", "datosNuevos" }` |
| DELETE | `/api/festivos/eliminar/{idTipo}/{nombre}` | Elimina un festivo de un tipo |

Las peticiones pasan por un validador antes de llegar al controlador. Una fecha que no existe (por ejemplo, 30 de febrero) se rechaza con `Fecha No valida` sin consultar la base.

## Microservicio 2: API Calendario

Proyecto Maven multimódulo con arquitectura Onion. Las dependencias apuntan hacia el centro: `presentacion -> aplicacion -> core -> dominio`, e `infraestructura` implementa las interfaces de `core`. La lógica de negocio no depende de JPA ni de HTTP, solo de interfaces.

### Modelo de datos (PostgreSQL)

```text
Tipo                         Calendario
-----------------            ------------------------------
Id      INTEGER PK  <----    IdTipo      INTEGER FK
Tipo    VARCHAR(50)          Id          SERIAL PK
                             Fecha       DATE  (índice único)
                             Descripcion VARCHAR(100)
```

`Tipo` se llena al crear el contenedor con `DML_Calendario.sql`: 1 = Día laboral, 2 = Fin de Semana, 3 = Día festivo. El índice único sobre `Fecha` impide que un día quede guardado dos veces.

### Cómo se genera un año

Al llamar `GET /api/calendario/generar/{anio}`:

1. `FestivoServicioExterno` hace **una sola** petición a `FESTIVOS_API_URL/{anio}`, es decir, a `/api/festivos/obtener/{anio}` de la API Festivos.
2. `CalendarioServicio` pone esos festivos en un mapa `fecha -> nombre` en memoria.
3. Recorre el año día por día, del 1 de enero al 31 de diciembre:
   - si la fecha está en el mapa, es **Día festivo** y la descripción es el nombre del festivo;
   - si no, y es sábado o domingo, es **Fin de Semana**;
   - si no, es **Día laboral**.
   En los dos últimos casos la descripción es el nombre del día.
4. Borra lo que hubiera de ese año y guarda los días nuevos.
5. Responde `true`. Si algo falla (por ejemplo, la API Festivos no responde) responde `false` y deja el error en el log.

### Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/tipos/listar` | Catálogo de tipos de día |
| GET | `/api/calendario/generar/{anio}` | Genera y guarda el calendario del año. Responde `true` o `false` |
| GET | `/api/calendario/listar/{anio}` | Días guardados del año con su tipo y descripción |

## Orquestación con Docker Compose

`docker-compose.yml` define los 4 servicios, la red `redfestivos` y dos volúmenes (`mongo_festivos`, `postgres_calendario`) para que los datos no se pierdan al apagar los contenedores.

### Orden de arranque

Cada servicio declara de quién depende con `depends_on` y `condition: service_healthy`, y cada base de datos y la API Festivos tienen un `healthcheck`. Así Docker no arranca un servicio hasta que el anterior está realmente listo, no solo encendido:

```text
dockerbdfestivos (healthy) ──> dockerapifestivos (healthy) ──┐
                                                             ├──> dockerapicalendario
dockerbdcalendario (healthy) ────────────────────────────────┘
```

| Servicio | Healthcheck |
|---|---|
| dockerbdfestivos | `mongosh` ejecuta `db.adminCommand('ping')` |
| dockerapifestivos | `wget` a `http://localhost:3030/` |
| dockerbdcalendario | `pg_isready -U postgres -d calendario` |

La API Calendario espera a las dos: necesita PostgreSQL para guardar y la API Festivos para clasificar los días.

### Inicialización de las bases de datos

Las imágenes oficiales de MongoDB y PostgreSQL ejecutan los scripts de `/docker-entrypoint-initdb.d/` **solo cuando el volumen está vacío**, es decir, la primera vez:

- MongoDB monta `bd-festivos/iniciarBDFestivos.js` como volumen de solo lectura.
- PostgreSQL usa una imagen propia (`bd-calendario/Dockerfile`) que copia el DDL y el DML, numerados `01_` y `02_` para que se ejecuten en ese orden.

### Imágenes de las APIs

- **API Festivos:** `node:22-alpine`. Instala solo las dependencias de producción con `npm ci --omit=dev` y arranca con `node app.js`.
- **API Calendario:** compilación en dos etapas. La primera usa `maven:3.9-eclipse-temurin-17` para compilar el proyecto. La segunda solo copia el `.jar` sobre `eclipse-temurin:17-jre`, así la imagen final no lleva Maven ni el código fuente.

### Variables de entorno

| Servicio | Variable | Valor en Docker |
|---|---|---|
| apifestivos | `PORT` | `3030` |
| apifestivos | `MONGO_URI` | `mongodb://dockerbdfestivos:27017/festivos_db` |
| apifestivos | `DB_NAME` | `festivos_db` |
| apicalendario | `SERVER_PORT` | `8080` |
| apicalendario | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://dockerbdcalendario:5432/calendario` |
| apicalendario | `SPRING_DATASOURCE_USERNAME` / `PASSWORD` | `postgres` / `${POSTGRES_PASSWORD:-postgres}` |
| apicalendario | `FESTIVOS_API_URL` | `http://dockerapifestivos:3030/api/festivos/obtener` |

La contraseña de PostgreSQL se puede cambiar con un archivo `.env` (excluido del repositorio por `.gitignore`):

```env
POSTGRES_PASSWORD=otra_clave
```

## Ejecución

Requisito: Docker Desktop encendido ("Engine running"). Desde la carpeta del proyecto, en CMD:

```cmd
:: Construir las imágenes y levantar los 4 contenedores en segundo plano
docker compose up --build -d

:: Ver el estado: los 4 deben estar "Up"; las bases y la API Festivos además "(healthy)"
docker compose ps
```

La primera vez tarda unos minutos porque descarga las imágenes base y compila la API Calendario con Maven dentro del contenedor. Las siguientes veces usa la caché y tarda segundos.

Otros comandos útiles:

```cmd
:: Ver los registros de un servicio
docker compose logs --tail 80 apicalendario

:: Reconstruir y relanzar solo un servicio
docker compose up --build -d apifestivos

:: Detener y eliminar los contenedores (los datos se conservan en los volúmenes)
docker compose down

:: Empezar de cero, borrando también los datos (vuelve a ejecutar los scripts de inicialización)
docker compose down -v
```

## Pruebas

**Swagger:**

- API Festivos: http://localhost:3000/api-docs
- API Calendario: http://localhost:8090/swagger-ui/index.html

**API Festivos:**

| Solicitud | Respuesta esperada |
|---|---|
| `GET http://localhost:3000/api/festivos/verificar/2023/6/12` | `Es Festivo` (Corpus Christi) |
| `GET http://localhost:3000/api/festivos/verificar/2023/6/13` | `No es festivo` |
| `GET http://localhost:3000/api/festivos/verificar/2023/2/30` | `Fecha No valida` |
| `GET http://localhost:3000/api/festivos/obtener/2027` | Lista de los 19 festivos de 2027 |

**API Calendario (prueba de integración):**

| Solicitud | Respuesta esperada |
|---|---|
| `GET http://localhost:8090/api/tipos/listar` | Los 3 tipos de día |
| `GET http://localhost:8090/api/calendario/generar/2027` | `true`: consulta los festivos a la otra API y guarda los 365 días |
| `GET http://localhost:8090/api/calendario/listar/2027` | 365 días: 246 laborales, 100 de fin de semana y 19 festivos |
| `GET http://localhost:8090/api/calendario/generar/2028` | `true`, y `listar/2028` devuelve 366 días (año bisiesto) |
| Llamar dos veces `generar/2027` | Siguen siendo 365 días, no se duplican |
| `GET http://localhost:8090/api/calendario/generar/abc` | `400 Bad Request` |

Ejemplo de un día en la respuesta de `listar`:

```json
{ "id": 1, "fecha": "2027-01-01", "tipo": { "id": 3, "tipo": "Día festivo" }, "descripcion": "Año Nuevo" }
```

Festivos de 2027 que quedan guardados en el calendario:

| Fecha | Festivo | Fecha | Festivo |
|---|---|---|---|
| 01-01 | Año Nuevo | 07-05 | San Pedro y San Pablo |
| 01-11 | Santos Reyes | 07-20 | Día de la Independencia |
| 03-22 | San José | 08-07 | Batalla de Boyacá |
| 03-25 | Jueves Santo | 08-16 | Asunción de la Virgen |
| 03-26 | Viernes Santo | 10-18 | Día de la Raza |
| 03-28 | Domingo de Pascua | 11-01 | Todos los Santos |
| 05-01 | Día del Trabajo | 11-15 | Independencia de Cartagena |
| 05-10 | Ascensión del Señor | 12-08 | Inmaculada Concepción |
| 05-31 | Corpus Christi | 12-25 | Navidad |
| 06-07 | Sagrado Corazón de Jesús | | |

Validación directa en la base de datos:

```cmd
docker exec -it dockerbdcalendario psql -U postgres -d calendario -c "SELECT t.tipo, COUNT(*) FROM calendario c JOIN tipo t ON t.id = c.idtipo WHERE EXTRACT(YEAR FROM c.fecha) = 2027 GROUP BY t.tipo;"
```

## Evidencias

Capturas tomadas el 26 de noviembre de 2026 con la solución corriendo en Docker Desktop. El documento de evidencias completo, con el flujo y los resultados de las pruebas, está en [documentacion/Documento_Evidencias_Examen_Final.pdf](documentacion/Documento_Evidencias_Examen_Final.pdf) (también en [Word](documentacion/Documento_Evidencias_Examen_Final.docx)).

**1. Construcción y arranque** (`docker compose up --build -d`): las 3 imágenes construidas y los 4 contenedores levantados.

![Construcción](evidencias/01_docker_compose_build.png)

**2. Estado de los contenedores** (`docker compose ps`): los 4 en ejecución; las dos bases y la API Festivos en estado *healthy*.

![docker compose ps](evidencias/02_docker_compose_ps.png)

**3. Swagger de la API Festivos.**

![Swagger API Festivos](evidencias/03_swagger_api_festivos.png)

**4. Verificación de un festivo:** el 12 de junio de 2023 (Corpus Christi) es festivo.

![Verificar festivo](evidencias/04_verificar_festivo_2023_6_12.png)

**5. Swagger de la API Calendario.**

![Swagger API Calendario](evidencias/05_swagger_api_calendario.png)

**6. Integración entre las dos APIs:** la API Calendario genera el año 2027 consultando los festivos a la API Festivos.

![Generar calendario 2027](evidencias/06_generar_calendario_2027_integracion.png)

**7. Calendario 2027 guardado en PostgreSQL**, con cada día clasificado.

![Listar calendario 2027](evidencias/07_listar_calendario_2027.png)

## Decisiones de diseño

- **Una sola consulta a la API Festivos por año.** La API Calendario pide la lista completa una vez, la deja en memoria y compara cada fecha contra ella, en lugar de hacer 365 llamadas por la red.
- **Regenerar un año es seguro.** Si el año ya existe, se borra y se vuelve a generar. Por eso los `id` de los días cambian cada vez que se genera el mismo año.
- **Un festivo que cae en fin de semana se clasifica como festivo**, según el enunciado ("fin de semana: sábado y domingo no festivo"). Es el caso del Domingo de Pascua.
- **Las URL y credenciales llegan por variables de entorno**, con valores por defecto en `application.properties`. El mismo código funciona en local y dentro de Docker sin recompilar.
- **Swagger de la API Festivos usa una URL relativa**, para que funcione desde el equipo aunque la API corra en el puerto interno 3030 del contenedor.
- **Las bases se inicializan solas** con los scripts de `docker-entrypoint-initdb.d`. No hay que ejecutar nada a mano después de levantar los contenedores.
- **Compilación en dos etapas para la API Calendario**, para que la imagen final sea más liviana y no incluya herramientas de compilación.
- **No se usa la API de división política** vista en clase: esa era solo el ejemplo del docente. La solución integra únicamente las dos APIs del curso (Festivos y Calendario).

## Solución de problemas

| Síntoma | Causa probable | Qué hacer |
|---|---|---|
| `docker compose` no responde o dice que no encuentra el motor | Docker Desktop apagado | Abrir Docker Desktop y esperar a "Engine running" |
| Error `port is already allocated` | Otro programa usa el puerto 3000, 8090, 5433 o 27018 | Cerrar ese programa o cambiar el puerto izquierdo en `docker-compose.yml` |
| `generar` responde `false` | La API Calendario no pudo hablar con la API Festivos | `docker compose logs --tail 80 apicalendario` y comprobar que `dockerapifestivos` esté *healthy* |
| La base de festivos está vacía | El volumen ya existía con datos viejos y el script no se volvió a ejecutar | `docker compose down -v` y `docker compose up --build -d` |
| Se cambió un festivo con el CRUD pero el calendario no lo refleja | El calendario guarda una foto del momento en que se generó | Volver a llamar `generar/{anio}` |
