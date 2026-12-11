# 001 · Dónde vive el negocio

| | |
|---|---|
| **Contexto** | La aplicación se regenera desde `open-aleph.jh`. El generador sobrescribe sus propios archivos sin preguntar, y todo lo que no sea un archivo suyo sobrevive a una regeneración. Las reglas de negocio —la búsqueda federada, la unificación de obras, los préstamos del catálogo propio— no las puede escribir ningún generador: dependen de qué significa que dos libros sean el mismo. |
| **Decisión** | El código de negocio vive en paquetes `catalogo/` que el generador no toca: `service/catalogo/`, `web/rest/catalogo/`, `repository/catalogo/` y `test/…/catalogo/`. Los endpoints propios conviven con los generados sin pisarlos: `/api/catalogo/busqueda` al lado de `/api/obras`. El servicio propio inyecta el generado y le agrega la regla alrededor. Los tests van en su propio paquete, con lo que el generador nunca los sobrescribe. |
| **Consecuencias** | Más indirección y más clases que lo que JHipster genera: para una regla nueva hay un service, un resource y un test de los nuestros, aparte de lo generado. A cambio, regenerar deja de ser un evento riesgoso: el modelo puede cambiar, el generador puede volver a correr, y lo nuestro sigue ahí. También queda un solo lugar donde buscar el negocio, que es lo que hace falta cuando hay que mantenerlo seis meses después. |
| **Alternativas** | Editar los servicios y los resources generados: funciona hasta la próxima regeneración, y entonces se pierde el trabajo sin dejar rastro. Descartada. · Congelar el generador y no volver a correrlo: el proyecto deja de poder cambiar el modelo, que es la mitad de lo que JHipster aporta. Descartada. · Poner el negocio en las entidades: las entidades son la estructura, no el comportamiento; y el comportamiento es lo que el generador no sabe escribir. Descartada. |

**Referencias**: `docs/specs/001-busqueda-federada.md` · `docs/specs/002-prestamos.md`
