import { Injectable, inject } from '@angular/core';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { StateStorageService } from 'app/core/auth/state-storage.service';

import { IObraUnificada } from './busqueda.model';

/**
 * Cliente de la busqueda federada.
 *
 * La busqueda se pide en streaming: el servidor manda cada obra en el momento en
 * que la encuentra y esta clase la entrega a medida, para que la pantalla la pueda
 * ir pintando sin esperar a que terminen todas las fuentes.
 */
@Injectable({ providedIn: 'root' })
export class BusquedaService {
  private readonly applicationConfigService = inject(ApplicationConfigService);
  private readonly stateStorageService = inject(StateStorageService);
  private readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/catalogo/busqueda');

  /**
   * Busca un termino y entrega cada obra a medida que llega.
   *
   * @param termino lo que se busca
   * @param alRecibir se llama por cada obra que aparece o que cambia
   * @param signal para poder cortar la busqueda
   */
  async buscar(termino: string, alRecibir: (obra: IObraUnificada) => void, signal?: AbortSignal): Promise<void> {
    const token = this.stateStorageService.getAuthenticationToken();
    const respuesta = await fetch(`${this.resourceUrl}?termino=${encodeURIComponent(termino)}`, {
      headers: token ? { Authorization: `Bearer ${token}` } : {},
      signal,
    });

    if (!respuesta.ok || !respuesta.body) {
      throw new Error(`La busqueda fallo con codigo ${respuesta.status}`);
    }

    const lector = respuesta.body.getReader();
    const decodificador = new TextDecoder();
    let buffer = '';

    for (;;) {
      const { done, value } = await lector.read();
      if (done) {
        break;
      }
      buffer += decodificador.decode(value, { stream: true });

      // Un evento de server sent events termina con una linea en blanco.
      let corte: number;
      while ((corte = buffer.indexOf('\n\n')) !== -1) {
        const bloque = buffer.slice(0, corte);
        buffer = buffer.slice(corte + 2);
        const datos = bloque
          .split('\n')
          .filter(linea => linea.startsWith('data:'))
          .map(linea => linea.slice(5).trim())
          .join('');
        if (!datos) {
          continue;
        }
        alRecibir(JSON.parse(datos) as IObraUnificada);
      }
    }
  }
}
