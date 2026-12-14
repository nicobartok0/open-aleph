import { Injectable } from '@angular/core';

/**
 * Registro del service worker del portal.
 *
 * El service worker es el que hace que el portal se pueda instalar y siga
 * funcionando sin conexion (spec 003). Vive en la raiz del sitio (sw.js) y lo
 * registramos nosotros, con Workbox como libreria de estrategias.
 */
@Injectable({ providedIn: 'root' })
export class PwaService {
  private readonly registrado = this.registrarAhora();

  /** Registra el service worker y devuelve el registro, o null si no se pudo. */
  registrar(): Promise<ServiceWorkerRegistration | null> {
    return this.registrado;
  }

  private registrarAhora(): Promise<ServiceWorkerRegistration | null> {
    if (!('serviceWorker' in navigator)) {
      return Promise.resolve(null);
    }

    const registrar = (): Promise<ServiceWorkerRegistration | null> => navigator.serviceWorker.register('/sw.js').catch(() => null);

    // Si la pagina ya termino de cargar, el evento "load" no vuelve a pasar:
    // hay que registrar derecho.
    if (document.readyState === 'complete') {
      return registrar();
    }
    return new Promise<ServiceWorkerRegistration | null>(resolve => {
      window.addEventListener('load', () => resolve(registrar()));
    });
  }
}
