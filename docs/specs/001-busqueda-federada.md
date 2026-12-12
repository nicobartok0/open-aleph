**1. Contexto y objetivo**
Esta regla define el criterio que hay que utilizar al hacer la búsqueda de los distintos libros de las distintas bibliotecas. La idea es unificar varias fuentes independientes normalizando sus salidas y uniendo libros que tienen títulos ligeramente distintos. Hoy el usuario que busca un libro tiene que abrir un catálogo por cada biblioteca; con esta regla el portal consulta a todos a la vez y muestra una sola lista.

**2. Definiciones**
Obra: Libro escrito por un autor que viene de una fuente. Cada fuente tiene un formato distinto, pero la obra deberá tener un solo formato unificado.

Fuente: Lugar del que se extrae la obra con sus datos. Por ejemplo, Open Library o Apple Books. Cada fuente se identifica con un tipo propio, y es la que dice de qué manera hay que leer sus resultados.

Fuente activa: Fuente que participa de las búsquedas. Una fuente se puede desactivar sin borrar lo que ya se consultó.

Título canónico: El título de una obra una vez que se le quitan las diferencias que no la identifican: las mayúsculas, las tildes, los artículos del idioma y los calificativos que el catálogo le agrega para describir la edición, como "(Ilustrado)", "y otros relatos" o "n. edición". "Las Noches Blancas", "Noches Blancas" y "Noches Blancas (Ilustrado)" tienen el mismo título canónico: "noches blancas".

Autor canónico: El apellido del autor junto con la inicial de su nombre, de manera que "Fiódor Dostoievski", "F. Dostoievski" y "Dostoievsky, F." sean el mismo autor. Como los catálogos escriben los apellidos de varias maneras, dos apellidos se consideran el mismo cuando se diferencian en dos letras o menos. Cuando el autor viene en otro alfabeto o no viene, el autor canónico queda vacío y la obra no se une con ninguna otra.

Consulta: Una búsqueda hecha en el portal, con su término, el momento en que se hizo y cuántas obras encontró antes y después de unificar.

Resultado de la consulta: Lo que respondió una fuente para una consulta, tal cual lo respondió, más la obra a la que quedó unido. Guardar el resultado crudo es lo que permite después mostrar de qué fuente salió cada una de las obras.

**3. Comportamiento esperado**
El sistema recibe un término de búsqueda. Luego, hace la búsqueda en todas las fuentes activas, incluída la base de datos propia de Open Aleph. Luego, muestra el libro en el momento en el que encuentra el primer resultado, independientemente de si ya encontró los demás. A medida se vayan encontrando, van apareciendo las fuentes bajo el título, pero todas perteneciendo a la misma obra que va a estar enmarcada en un solo cuadro como si fuese un solo resultado. Debe haber un recuadro de respuesta por obra distinta e independiente.

Dos resultados son la misma obra cuando su título canónico coincide y su autor canónico coincide. Si el autor canónico de alguno de los dos está vacío, no se unen.

De cada obra que se muestra se ve su título canónico, su autor canónico, el año más bajo de los que informó cada fuente, que es el de la primera publicación, y la portada de la primera fuente que la trajo.

El sistema guarda la consulta con su duración, con la cantidad de resultados que trajeron las fuentes entre todas y con la cantidad de obras que quedaron después de unificar, junto con el resultado crudo de cada fuente.

**4. Casos borde**
Título en otro idioma: Si se busca un título en español y se encuentra la misma con un título en otro alfabeto, también debe existir dentro de la respuesta. Ejemplo: Buscar "Noches Blancas" de Dostoievsky debe mostrar los resultados encontrados, incluso cuando el título del libro sea "Белые ночи".

Autor escrito de forma distinta: Una misma obra de un mismo autor no debe aparecer como obras distintas porque el nombre del mismo esté escrito de forma distinta. Ejemplo: "Dostoievsky", "Dostoyevski" y "Dostoevsky" deben referenciar al mismo autor en la búsqueda de un libro, no resultados independientes.

Mismo título, autor distinto: Dos obras que comparten título canónico pero tienen autores distintos son obras distintas y se muestran en recuadros separados. Ejemplo: "Noches Blancas" de Dostoievsky y "Noches Blancas" de GREEN, que aparecen en la misma fuente, no se pueden unir.

Autor ausente o en otro alfabeto: Un resultado sin autor no se une con ningún otro, ni aunque el título canónico coincida. Se muestra como una obra propia, con su fuente.

Autor con varios nombres escritos: Cuando el autor viene con más de un nombre, separados por "y", por una barra o por un punto y coma, se identifica por el primero, que es el principal. "Fiodor Dostoyevski & Golden Deer Classics" es el mismo autor que "Fiodor Dostoyevski".

Título con calificativo: Un título que el catálogo califica para describir la edición es la misma obra que el título sin calificar. Ejemplo: "Noches Blancas (Ilustrado)" y "Noches Blancas" se muestran en un solo recuadro con las dos fuentes.

Una fuente que falla o tarda mucho: La búsqueda no falla. Se sigue mostrando lo que trajeron las demás fuentes y esa fuente no aparece en el recuadro de ninguna obra. Como los resultados ya se van mostrando a medida que llegan, una fuente que no contesta no impide ver lo que ya se encontró.

Sin resultados: Si ninguna fuente tiene coincidencias, la búsqueda muestra una lista vacía y no es un error.

**5. Criterios de aceptación**
Al buscar un título, se muestra el libro al momento de obtenerlo de la primera fuente, sin esperar a que terminen las demás.

Se muestran las fuentes como símbolos dentro de la casilla que corresponde a la obra.

Todas las fuentes distintas unifican una única obra normalizada.

Cuando la misma obra aparece en dos fuentes, aparece una sola vez en la respuesta, con las dos fuentes listadas dentro de su recuadro.

Cuando dos obras comparten título canónico pero tienen autores distintos, aparecen en dos recuadros separados.

Un resultado cuyo autor no se puede identificar aparece en su propio recuadro y no se une con ningún otro.

Cuando una fuente no responde, la búsqueda devuelve los resultados de las demás fuentes y no devuelve un error.

Cuando ninguna fuente tiene coincidencias, la respuesta trae cero obras y no es un error.

**6. Fuera del alcance**
Mostrar traducciones de la obra.

Abrir y descargar pdf.

El orden en que se muestran las obras dentro de la respuesta.

La cantidad máxima de resultados que se piden a cada fuente.

Una pantalla propia de detalle de la obra: por ahora la información de las fuentes se ve dentro del recuadro de la búsqueda.

**Referencias**
Entidades: `Fuente`, `Obra`, `Autor`, `Edicion`, `Consulta`, `ResultadoDeConsulta`
Spec 003 — búsqueda sin conexión
ADR 001 — dónde vive el negocio
