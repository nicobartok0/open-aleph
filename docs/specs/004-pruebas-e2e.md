**1. Contexto y objetivo**
El portal muestra las obras que devuelve la búsqueda federada, y las muestra de a medida que llegan. Esa pantalla es lo primero que ve el usuario, así que hay que probarla en un navegador de verdad y no solamente con tests de unidad del backend. Esta regla define qué se comprueba con Playwright: que la búsqueda se vea, que las obras de varias fuentes queden en un solo recuadro con todas sus fuentes, y que no se espere a que terminen todas las fuentes para mostrar la primera.

**2. Definiciones**
Prueba E2E: Una prueba que abre la aplicación en un navegador y la usa como la usaría una persona. Vive en `tests/e2e/` y corre con Playwright.

Fixture: Una respuesta preparada que se le da al navegador en lugar de la respuesta real. Sirve para que la prueba no dependa de que Open Library o Apple Books estén respondiendo ese día.

Prueba contra las fuentes reales: Una prueba que deja que la aplicación consulte las APIs de verdad. Comprueba más, pero depende de internet y de que los catálogos externos no limiten las consultas.

**3. Comportamiento esperado**
Las pruebas E2E entran a la aplicación como un usuario más, buscan un título y comprueban lo que queda en pantalla.

Con el fixture, la prueba comprueba que las obras se muestran una sola vez aunque vengan de varias fuentes, y que en el recuadro de cada obra aparecen las fuentes de las que salió.

Contra las fuentes reales, la prueba comprueba que la primera obra aparece antes de que terminen todas las fuentes, y que las obras mostradas traen al menos una fuente.

**4. Casos borde**
Una búsqueda sin coincidencias: La pantalla no muestra obras y avisa que no encontró nada. No es un error.

Una fuente que no responde: La búsqueda sigue mostrando lo que trajeron las demás fuentes. La prueba lo comprueba con un fixture en el que una fuente viene vacía.

La misma obra con distinta grafía del apellido: Aparece una sola vez, con las fuentes de las dos apariciones. Es el caso que más importa, porque es el que distingue un portal federado de un buscador común.

Sin sesión iniciada: La pantalla de búsqueda no se abre y el usuario va al login. La prueba lo comprueba.

**5. Criterios de aceptación**
Con el fixture de dos fuentes que traen la misma obra, la pantalla muestra un solo recuadro para esa obra y en el recuadro aparecen las dos fuentes.

Con el fixture de una obra que no trae autor, la obra se muestra igual, con la indicación de que el autor es desconocido.

Con una búsqueda sin coincidencias, la pantalla avisa que no encontró obras y no muestra ninguna.

Sin sesión iniciada, la pantalla de búsqueda redirige al login.

Contra las fuentes reales, la primera obra aparece en pantalla antes de que termine la búsqueda.

Contra las fuentes reales, cada obra mostrada trae al menos una fuente.

**6. Fuera de alcance**
Que la prueba E2E compruebe la deduplicación en detalle: eso lo comprueban los tests de unidad de la regla, que son más rápidos y más específicos.

Que la prueba E2E dependa del orden en que llegan las obras: es el orden de las fuentes, que no es estable.

Las pruebas E2E en el pipeline: la etapa que corre el pipeline no tiene internet para las fuentes externas, así que lo que corre es la versión con fixture.

**Referencias**
Entidades: `Obra`, `Fuente`
Spec 001 — búsqueda federada con normalización y deduplicación
Spec 003 — búsqueda sin conexión
