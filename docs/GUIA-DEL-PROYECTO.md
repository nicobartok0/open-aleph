# Guía del proyecto · Open Aleph

> Para no perderse. Cada cosa: **dónde está**, **qué configura**, **para qué sirve** y **cuándo se toca**.
> Verificado contra el código a diciembre de 2026.

---

## 1 · Qué es esto

Un **portal unificado de bibliotecas**: buscás un libro y el portal consulta a la vez varios catálogos
(Open Library, Apple Books, Internet Archive) y el catálogo propio, y te muestra **una sola lista** donde
la misma obra aparece una vez con todas las fuentes de las que salió.

- **Backend**: Java 21 + Spring Boot 4 + JHipster 9.2 (monolito) → `:8080`
- **Front**: Angular 21 → `:4200`
- **Base**: PostgreSQL 18 (docker) → `:5432`
- **Regla de negocio**: la búsqueda federada con normalización y deduplicación

---

## 2 · Direcciones y puertos

| Qué | Dónde | Credenciales |
|---|---|---|
| Front (Angular) | http://localhost:4200 | — |
| Pantalla de búsqueda | http://localhost:4200/catalogo | `admin` / `admin` |
| API (Spring Boot) | http://localhost:8080 | — |
| Endpoint de búsqueda (streaming) | http://localhost:8080/api/catalogo/busqueda?termino=… | token JWT |
| Búsqueda completa (JSON) | http://localhost:8080/api/catalogo/busqueda/completa?termino=… | token JWT |
| API docs (Swagger) | http://localhost:8080/v3/api-docs | token JWT |
| Base de datos | `localhost:5432`, db `openAleph` | user `openAleph` |

> El front llama a la API por el **proxy** (`proxy.config.mjs`), que manda `/api`, `/management` y `/v3/api-docs`
> a `http://127.0.0.1:8080`. Por eso el front anda en `:4200` y la API en `:8080` sin configuracion extra.

---

## 3 · Cómo levantar todo (de cero, sin que se te escape nada)

Dentro del **dev container** (`code .` → *Reopen in Container*):

```bash
# 1) la base de datos
docker compose -f src/main/docker/postgresql.yml up -d

# 2) el backend  (deja la terminal ahí, ocupa :8080)
./mvnw

# 3) otra terminal: el front (:4200)
npm start

# 4) opcional: sembrar el catálogo propio (fuentes + libros de ejemplo)
node scripts/seed.mjs

# 5) probar la búsqueda de verdad (imprime las obras unificadas y el streaming)
node scripts/buscar.js "noches blancas"
```

Credenciales: `admin` / `admin`.

> **Si el backend no arranca**, casi siempre es que falta la base: el error dice
> `Connection to localhost:5432 refused`. Fijate que el paso 1 esté hecho.

---

## 4 · El mapa de carpetas

| Ruta | Qué hay | De quién es |
|------|---------|-------------|
| `open-aleph.jh` | **el modelo**: las 8 entidades, sus campos y relaciones | **nuestro** |
| `src/main/java/.../service/catalogo/` | **la regla de negocio** (nuestro territorio) | **nuestro** |
| `src/main/java/.../web/rest/catalogo/` | **el endpoint** de búsqueda | **nuestro** |
| `src/main/webapp/app/catalogo/` | **la pantalla** de búsqueda | **nuestro** |
| `tests/e2e/` | las pruebas de navegador | **nuestro** |
| `docs/specs/`, `docs/decisiones/` | las specs y los ADR | **nuestro** |
| `scripts/` | `seed.mjs` y `buscar.js` (herramientas de la terminal) | **nuestro** |
| `src/main/java/.../domain/` | las entidades JPA | **del generador** |
| `src/main/java/.../repository/` | los repositorios de Spring Data | **del generador** |
| `src/main/java/.../service/{dto,mapper}/` | los DTO y los mapeos | **del generador** |
| `src/main/java/.../service/XxxService.java` | los servicios CRUD generados | **del generador** |
| `src/main/java/.../web/rest/XxxResource.java` | los endpoints CRUD generados | **del generador** |
| `src/main/webapp/app/entities/` | las pantallas CRUD de cada entidad | **del generador** |
| `src/main/java/.../config/SecurityConfiguration.java` | quién puede entrar a qué | **del generador** |
| `src/main/resources/config/liquibase/` | el esquema de la base (versionado) | **del generador** |
| `.jhipster/*.json`, `.yo-rc.json` | la **memoria del generador** | **del generador** |

> **La regla de la clase**: todo lo del generador se **pisa** en la próxima regeneración.
> Todo lo nuestro (`catalogo/`, `on-aleph.jh`, `docs/`, `scripts/`, `tests/e2e/`) **no se toca**.
> Si tocás un archivo generado, cuando regeneres lo perdés (y JHipster te va a preguntar por el conflicto).

---

## 5 · Nuestro territorio, archivo por archivo

### El modelo — `open-aleph.jh`

El **JDL** (JHipster Domain Language): el texto que describe el dominio.

| Bloque | Qué define |
|--------|-----------|
| `application { config { ... } }` | cómo es la app: `baseName openAleph`, `packageName ar.edu.um.isa.openaleph`, `authenticationType jwt`, `dev/prodDatabaseType postgresql`, `clientFramework angular`, `buildTool maven`, `enableTranslation true`, `nativeLanguage es` |
| `entity X { ... }` | las 8 entidades con sus campos y validaciones |
| `enum X { ... }` | los vocabularios cerrados (`TipoFuente`, `Idioma`, `FormatoLectura`, `EstadoEjemplar`) |
| `relationship ... { }` | cómo se relacionan (**las relaciones van SOLO acá**, nunca dentro de la entidad) |

**Las 8 entidades**: `Fuente` · `Obra` · `Autor` · `Edicion` · `Ejemplar` · `Prestamo` · `Consulta` · `ResultadoDeConsulta`.

> **Para cambiar el modelo**: editás el `.jh` y volvés a correr `jhipster jdl on-aleph.jh`.
> El `.jh` es la fuente de verdad: si el código y el `.jh` no coinciden, **el que está mal es el código**.

### La regla — `src/main/java/.../service/catalogo/`

| Archivo | Qué hace | Cuándo se toca |
|---|---|---|
| **`Normalizador.java`** | El corazón de la fusión. `tituloCanonico()` (sin mayúsculas, tildes, artículos ni calificativos de edición) y `autorCanonico()` (apellido + inicial, con **tolerancia de 2 letras** de diferencia). `autoresCompatibles()` decide si dos autores son el mismo. `distancia()` es el Levenshtein | si cambia la regla de "qué es el mismo título/autor" |
| **`BusquedaFederadaService.java`** | La regla: consulta las fuentes **en paralelo**, unifica los resultados, **avisa cada obra a medida que aparece** y sigue adelante si una fuente no responde. Filtra los resultados que no son del término | si cambia cómo se consulta o cómo se unifica |
| `FuenteDeLibros.java` | La **interfaz** de una fuente: `nombre()` y `buscar(termino)` | al agregar una fuente nueva |
| `ResultadoDeFuente.java` | Lo **crudo** que devuelve una fuente (idRemoto, titulo, autor, anio, puntaje, portadaUrl) | si cambia el formato crudo |
| `FuenteEncontrada.java` | De qué fuente vino una aparición | casi nunca |
| `ObraUnificada.java` | La obra ya unificada, con sus fuentes. **Es la vista de la búsqueda**, no la entidad de la base | si cambia lo que se muestra |
| `ConsumidorDeObras.java` | El gancho: se avisa cada obra que aparece (lo usa el streaming y los tests) | si cambia el streaming |
| **`fuentes/`** | Los 4 adaptadores: `OpenLibraryFuente`, `AppleBooksFuente`, `InternetArchiveFuente`, `CatalogoPropioFuente` (+ `ClienteHttp` y `RegistroDeFuentes`) | al agregar o ajustar una API |

### El endpoint — `src/main/java/.../web/rest/catalogo/BusquedaResource.java`

| Endpoint | Qué hace |
|---|---|
| `GET /api/catalogo/busqueda?termino=…` | **Streaming (SSE)**: `text/event-stream`, manda cada obra en el momento en que aparece |
| `GET /api/catalogo/busqueda/completa?termino=…` | Devuelve la lista entera en JSON (la que necesita cachear el modo sin conexión) |

> Requiere token (está bajo `/api/**`, que JHipster deja autenticado). El front lo manda con `fetch` + `Authorization`.

### La pantalla — `src/main/webapp/app/catalogo/`

| Archivo | Qué hace |
|---|---|
| `busqueda.component.ts` | El componente: el signal `termino`, el signal `obras`, y la fusión en el cliente (si la misma obra llega de dos fuentes, **le suma** las fuentes) |
| `busqueda.component.html` | La pantalla: el buscador, el contador de obras y fuentes, y una tarjeta por obra con sus badges de fuente |
| `busqueda.service.ts` | El cliente del streaming: `fetch` + `getReader()`, corta el flujo en los `\n\n` de cada evento |
| `busqueda.model.ts` | Las formas `IObraUnificada` e `IFuenteEncontrada` |
| `catalogo.routes.ts` | La ruta `/catalogo` |

> **La ruta y el menú** están agregados **en las agujas** del generador:
> `app/entities/entity.routes.ts` (aguja `jhipster-needle-add-entity-route`) y
> `app/layouts/navbar/navbar.html` (aguja `jhipster-needle-add-entity-to-menu`).
> Y las traducciones del menú en `src/main/webapp/i18n/{es,en}/global.json` (aguja `jhipster-needle-menu-add-entry`).

---

## 6 · Los archivos de configuración (qué cambiar en cada uno)

| Archivo | Qué configura | Lo típico |
|---|---|---|
| **`open-aleph.jh`** | el modelo y las opciones de la app | agregar una entidad o un campo |
| **`src/main/resources/config/application-dev.yml`** | el entorno **dev**: base en `localhost:5432`, puerto **8080**, logs en DEBUG, datos falsos | cambiar el puerto o la base |
| `src/main/resources/config/application-prod.yml` | el entorno **prod** | no se toca (es del generador) |
| `src/main/resources/logback-spring.xml` | **los logs**: appenders, niveles, formato | **acá va el appender a Logstash (ELK)** |
| **`package.json`** | los **scripts** de npm y las dependencias | `npm run e2e`, `npm run e2e:real`, `npm run webapp:build:dev` |
| **`playwright.config.ts`** | las pruebas E2E: `baseURL` (4200), `testDir` (`tests/e2e`), el report HTML en `evidencia/e2e/report` | cambiar la URL o el report |
| `pom.xml` | dependencias, versión de Java, plugins (JaCoCo, checkstyle…) | agregar la dependencia de Logstash |
| `angular.json` (en la **raíz**) | el build del front; el dev server en **4200** | casi nunca |
| `proxy.config.mjs` (en la **raíz**) | a qué backend manda el front | si cambia el puerto del backend |
| `.yo-rc.json` | **la memoria del generador** | **no se toca a mano** (se regenera) |
| `.jhipster/*.json` | la config de cada entidad | **no se toca a mano** |

### Los scripts que vas a usar

```bash
# front
npm start                      # dev server en :4200
npm run webapp:build:dev       # compila el front
npm run build                  # build de producción

# pruebas
npm run e2e                    # E2E con fixture (no necesita internet)
npm run e2e:real               # E2E contra las fuentes reales
npm run e2e:report             # abre el report HTML

# backend
./mvnw                         # levanta la app (dev)
./mvnw verify -Ptest           # suite completa: unitarios + integración con Testcontainers
./mvnw test -Dtest=BusquedaFederadaServiceTest    # solo la regla

# base
docker compose -f src/main/docker/postgresql.yml up -d
docker compose -f src/main/docker/postgresql.yml down -v      # ⚠ borra los datos

# herramientas
node scripts/seed.mjs          # siembra fuentes y libros de ejemplo
node scripts/buscar.js "termino"   # prueba la búsqueda real
```

---

## 7 · Docker: lo que hay y lo que falta

En `src/main/docker/` (todo del generador):

| Archivo | Qué levanta |
|---|---|
| `postgresql.yml` | la base (`:5432`) |
| `app.yml` | la app en modo producción |
| **`monitoring.yml`** | **Prometheus + Grafana** (métricas), NO es ELK |
| `services.yml` | base + los servicios de apoyo |
| `sonar.yml` | SonarQube |
| `jib/` | para construir la imagen con Jib |

> ⚠️ **Para el final falta el stack de ELK** (Elasticsearch + Logstash + Kibana), que es lo que pide el
> enunciado. El `monitoring.yml` de JHipster trae Prometheus y Grafana, que son **métricas**, no **logs**.
> Habrá que agregar un compose propio (por ejemplo `src/main/docker/elk.yml`) y el appender en `logback-spring.xml`.

---

## 8 · Dónde está cada cosa que te pueden preguntar

| Pregunta | Where |
|---|---|
| ¿Cuál es la regla de negocio? | `service/catalogo/BusquedaFederadaService.java` + `docs/specs/001-busqueda-federada.md` |
| ¿Cómo se decide que dos libros son el mismo? | `service/catalogo/Normalizador.java` + spec 001 §2 |
| ¿Qué tests hay de la regla? | `src/test/java/.../service/catalogo/BusquedaFederadaServiceTest.java` (10) |
| ¿Qué tests E2E hay? | `tests/e2e/busqueda.spec.ts` (4, con fixture) y `busqueda-fuentes-reales.spec.ts` (3, reales) |
| ¿Cómo se prueba en el navegador? | `npm run e2e` |
| ¿Cómo se muestran las obras? | `src/main/webapp/app/catalogo/busqueda/` |
| ¿Por qué la búsqueda llega por partes? | `web/rest/catalogo/BusquedaResource.java` + `docs/decisiones/002-busqueda-en-streaming.md` |
| ¿Por qué el negocio no está en `service/`? | `docs/decisiones/001-donde-vive-el-negocio.md` |
| ¿Qué le dijo el profe al agente? | `AGENTS.md` |
| ¿Qué pidió la cátedra? | `docs/specs/` (001 a 004) |
| ¿Cómo se levanta el entorno? | `.devcontainer/devcontainer.json` + `docs/` del README |

---

## 9 · Las trampas (las que ya se pagaron)

| Trampa | Qué hacer |
|---|---|
| `jhipster jdl` con el árbol de git sucio | **commit antes de regenerar**, siempre |
| Editar un archivo del generador | va a perder tus cambios en la próxima regeneración → poné el negocio en `catalogo/` |
| Declarar una relación dentro de la entidad | va en el bloque `relationship` (error: *unknown field type*) |
| `npm start` en una terminal y `./mvnw` en otra | si no, el front no encuentra la API |
| La base no levanta | el backend falla con *Connection refused* en 5432 |
| Regenerar y que el `.jhipster/` quede desfasado | borrá `.yo-rc.json` y `.jhipster/` y regenerá |
| Cambiar un campo del modelo y no regenerar | el código y el `.jh` dejan de coincidir → **el que está mal es el código** |
| Un `pkill -f` con un patrón que aparece en tu propia línea de comandos | te mata el shell (y el `docker exec` también) |

---

## 10 · Comandos de un día de trabajo

```bash
code .                                   # abrir el dev container
docker compose -f src/main/docker/postgresql.yml up -d
./mvnw                                   # terminal 1: backend
npm start                                # terminal 2: front
node scripts/buscar.js "noches blancas"  # terminal 3: probar de verdad
npm run e2e                              # las pruebas de navegador
./mvnw verify -Ptest                    # la suite del backend
git add -A && git commit -m "..." && git push
```
