# Open Aleph · guía para agentes

Monolito JHipster 9.2.0 — Spring Boot 4, Angular 21, PostgreSQL 18. Backend `:8080`, front `:4200`.

## Territorios

- GENERADO, no editar: domain/ repository/ service/dto/ service/mapper/ web/rest/ webapp/app/entities/
- COMPARTIDO, editar solo junto a un `jhipster-needle`
- NUESTRO: cualquier paquete `catalogo/`. Toda regla va acá.

## Comandos

- Backend `./mvnw` · Front `npm start` (puerto 4200)
- Un test: `./mvnw test -Dtest=BusquedaFederadaServiceTest`
- Sembrar el catálogo: `node scripts/seed.mjs`
- Ver los datos crudos de las fuentes: `node scripts/prueba-fuego.mjs "noches blancas"`
- No corras `jhipster jdl` salvo pedido explícito.

## Reglas

- El modelo se cambia en `open-aleph.jh`, nunca en el `.java`.
- Toda regla nueva necesita un test en `**/catalogo/`.
- Leé `docs/decisiones/` antes de proponer arquitectura.
- Leé `docs/specs/` antes de implementar: mandan sobre lo que se pida de palabra.
- La búsqueda se responde en streaming: las obras van apareciendo a medida que llegan.
- Los paths del API usan el plural que genera JHipster: /api/autors, /api/edicions, /api/ejemplars.
