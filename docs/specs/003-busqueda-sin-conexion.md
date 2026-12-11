**1. Contexto y objetivo**
El portal se usa desde el celular y desde la notebook, a veces con mala conexión o directamente sin señal. Hoy el portal es una página común que sin conexión no muestra nada. Esta regla define que el portal se pueda instalar como aplicación y que siga siendo usable sin conexión, mostrando la última búsqueda realizada.

**2. Definiciones**
Aplicación instalable: El portal agregado al dispositivo, que se abre en su propia ventana y se comporta como una aplicación, no como una pestaña de navegador.

Shell: El conjunto mínimo de archivos que el portal necesita para poder dibujarse en pantalla: la página, los estilos, los scripts y el manifiesto. Es lo que tiene que estar disponible sin conexión para que el portal se vea.

Service worker: El componente que queda en el navegador y decide, pedido por pedido, si la respuesta sale de la red o de lo que quedó guardado.

Última búsqueda: La última búsqueda que el usuario hizo en el portal, con los resultados con los que se quedó.

**3. Comportamiento esperado**
El portal declara un manifiesto con su nombre, sus íconos y el modo de ejecución, de modo que el navegador ofrezca instalarlo como aplicación.

Al Installarse, el service worker guarda el shell completo. A partir de ahí, abrir el portal sin conexión muestra la interfaz con normalidad.

Las respuestas de la API se piden primero a la red. Si la red responde, se usa esa respuesta y además queda guardada; si la red no responde, se usa la última respuesta guardada de esa misma consulta y el portal avisa que está mostrando información anterior.

La última búsqueda queda guardada, con sus resultados, y se muestra al abrir el portal sin conexión, aunque en ese momento no haya ninguna respuesta guardada de la API para ese término.

**4. Casos borde**
Sin conexión y sin nada guardado: Si el usuario nunca hizo una búsqueda y abre el portal sin conexión, el shell se muestra igual, pero no hay resultados y se avisa que no hay conexión y que no hay búsquedas anteriores.

Sin conexión con la última búsqueda guardada: Se muestran los resultados de la última búsqueda, con una indicación visible de que son los de la última búsqueda y no datos del momento.

Respuesta guardada que quedó vieja: Si la última respuesta guardada de una consulta es de hace días, se muestra igual, junto con la indicación de que es información anterior.

Consultas distintas con el mismo término: La respuesta guardada de una consulta se guarda con su término, de modo que pedir un término distinto no muestra los resultados de otro.

El storage del navegador está lleno: Si no se puede guardar una respuesta nueva porque el navegador no tiene espacio, el portal sigue funcionando y la búsqueda responde con los resultados de la red. Lo que no se pudo guardar simplemente no queda guardado.

**5. Criterios de aceptación**
Con el portal abierto y sin conexión, la interfaz se muestra completa, con su nombre, su búsqueda y su estructura.

Con el portal abierto y sin conexión, después de haber hecho una búsqueda, se muestran los resultados de esa última búsqueda y una indicación de que son los últimos conocidos.

Con conexión, los resultados de una búsqueda son los que devuelve el servidor en ese momento.

Con el portal abierto sin conexión y sin ninguna búsqueda previa, no se muestran resultados y se avisa que no hay conexión.

**6. Fuera del alcance**
Notificaciones push al usuario y avisos de vencimiento de un préstamo.

Sincronización en segundo plano: no se manda nada al servidor cuando el dispositivo recupera la conexión.

Guardar resultados de búsquedas distintas a la última: sólo se conserva la última búsqueda.

Indicación de que una aplicación está disponible para instalar más allá de la que da el propio navegador.

**Referencias**
Entidades: `Obra`, `Fuente`, `Edicion` (las que se muestran en el resultado)
Spec 001 — búsqueda federada con normalización y deduplicación
ADR 001 — dónde vive el negocio
