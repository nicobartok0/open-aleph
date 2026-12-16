# Open Aleph

Portal unificado de bibliotecas. Una sola búsqueda consulta el catálogo propio y
varios catálogos externos (Open Library, Apple Books, Internet Archive) y
devuelve **una sola lista de obras**, sin repetir las que aparecen en más de una
fuente.

Monolito **JHipster 9.2.0** · Spring Boot 4.0.10 · Angular 21.2.27 · PostgreSQL 18.

## Cómo se levanta

Dentro del dev container, un solo comando levanta todo (docker interno,
postgres, la app, el front, ELK y el catálogo sembrado):

```bash
./scripts/setup_openaleph.sh
```

O a mano:

```bash
# 1) la base
docker compose -f src/main/docker/postgresql.yml up -d

# 2) el backend (http://localhost:8080)
./mvnw verify -DskipTests && java -jar target/open-aleph-0.0.1-SNAPSHOT.jar

# 3) el front (http://localhost:4200/catalogo)
npm install --legacy-peer-deps && npm start
```

Usuario y contraseña: `admin` / `admin`.

Para tener datos: `node scripts/seed.mjs` (siembra el catálogo propio).

## Qué integra

|                    | Qué es                                                                                                              | Dónde está                                          |
| ------------------ | ------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------- |
| **PWA**            | Service worker con **Workbox**: instalable y **funciona sin conexión** (se ve la última búsqueda)                   | `src/main/webapp/sw.js`, `manifest.webapp`          |
| **Test de unidad** | Backend (JUnit 5) y front (vitest)                                                                                  | `src/test/java/...`, `src/main/webapp/**/*.spec.ts` |
| **E2E**            | **Playwright**: 9 pruebas (4 con datos preparado, 3 contra las fuentes reales, 2 de la PWA)                         | `tests/e2e/`                                        |
| **Logs**           | **ELK**: la app escribe a Logstash, Kibana los muestra                                                              | `src/main/docker/elk.yml`                           |
| **CI**             | **GitHub Actions** con 5 quality gates (suite, cobertura de lo nuevo, arquitectura, vulnerabilidades, firma humana) | `.github/workflows/main.yml`                        |

```bash
npm run e2e                    # las E2E
npm run e2e:real               # solo las que van contra las fuentes reales
./mvnw verify -Ptest           # los tests del backend
npm test                       # los tests del front
docker compose -f src/main/docker/elk.yml up -d   # Elasticsearch + Logstash + Kibana
```

## Cómo está hecho

| Cosa                                                  | Dónde                                 |
| ----------------------------------------------------- | ------------------------------------- |
| El modelo (JDL, fuente de verdad)                     | `open-aleph.jh`                       |
| La regla de búsqueda y los adaptadores de las fuentes | `src/main/java/.../service/catalogo/` |
| La pantalla de búsqueda                               | `src/main/webapp/app/catalogo/`       |
| Las specs (qué tiene que hacer)                       | `docs/specs/`                         |
| Las decisiones (por qué está hecho así)               | `docs/decisiones/`                    |
| La evidencia (capturas)                               | `evidencia/`                          |
| La guía para los agentes                              | `AGENTS.md`                           |

El resto del código lo generó JHipster y no se toca a mano.
