/**
 * Service worker del portal, con Workbox.
 *
 * Workbox se carga desde el CDN: no hace falta compilar nada ni agregar pasos al
 * build, y el service worker queda a la vista en el repositorio.
 *
 * Las estrategias:
 *  - el shell (lo minimo para dibujar la pantalla) se precachea al instalar;
 *  - la API se pide primero a la red y, si no hay red, se usa la ultima
 *    respuesta guardada (NetworkFirst), con un tope de espera y con expiracion;
 *  - los recursos estaticos se sirven de la cache y se actualizan en segundo plano.
 *
 * Asi el portal se abre sin conexion y muestra la ultima busqueda hecha.
 */

/* global workbox, importScripts */

importScripts('https://storage.googleapis.com/workbox-cdn/releases/7.4.0/workbox-sw.js');

// El shell: lo minimo para que la pantalla se dibuja sin conexion.
workbox.precaching.precacheAndRoute(['/', '/index.html', '/manifest.webapp']);

// La API: primero la red; si no hay red, la ultima respuesta guardada.
workbox.routing.registerRoute(
  ({ url }) => url.pathname.startsWith('/api/'),
  new workbox.strategies.NetworkFirst({
    cacheName: 'open-aleph-api',
    networkTimeoutSeconds: 3,
    plugins: [
      new workbox.expiration.ExpirationPlugin({
        maxEntries: 50,
        maxAgeSeconds: 24 * 60 * 60,
        purgeOnQuotaError: true,
      }),
    ],
  }),
);

// Los recursos estaticos: rapidos y siempre frescos despues de la primera vez.
workbox.routing.registerRoute(
  ({ request }) => ['style', 'script', 'font', 'image'].includes(request.destination),
  new workbox.strategies.StaleWhileRevalidate({
    cacheName: 'open-aleph-estaticos',
  }),
);

// La navegacion: sin red, se dibuja la ultima pantalla guardada.
workbox.routing.registerRoute(
  ({ request }) => request.mode === 'navigate',
  new workbox.strategies.NetworkFirst({
    cacheName: 'open-aleph-shell',
    networkTimeoutSeconds: 3,
  }),
);
