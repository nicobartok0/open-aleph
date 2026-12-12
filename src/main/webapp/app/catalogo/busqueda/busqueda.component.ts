import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { BusquedaService } from './busqueda.service';
import { IObraUnificada } from './busqueda.model';

/**
 * La pantalla de busqueda del portal.
 *
 * Las obras van apareciendo a medida que las encuentra cada fuente: la primera
 * se ve en el primerFound y la ultima cuando termina la fuente mas lenta.
 */
@Component({
  selector: 'jhi-busqueda',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './busqueda.component.html',
  imports: [FormsModule],
})
export class Busqueda {
  readonly termino = signal('');
  readonly obras = signal<IObraUnificada[]>([]);
  readonly buscando = signal(false);
  readonly error = signal<string | null>(null);

  private readonly busquedaService = inject(BusquedaService);
  private readonly indice = new Map<string, IObraUnificada>();
  private control: AbortController | null = null;

  buscar(): void {
    const termino = this.termino().trim();
    if (!termino) {
      return;
    }

    this.control?.abort();
    const control = new AbortController();
    this.control = control;

    this.indice.clear();
    this.obras.set([]);
    this.error.set(null);
    this.buscando.set(true);

    this.busquedaService
      .buscar(
        termino,
        obra => {
          if (control.signal.aborted) {
            return;
          }
          // La misma obra puede llegar varias veces, cuando otra fuente la trae
          // tambien: se reemplaza en el mismo lugar.
          this.indice.set(this.clave(obra), obra);
          this.obras.set([...this.indice.values()]);
        },
        control.signal,
      )
      .catch(() => {
        if (!control.signal.aborted) {
          this.error.set('No se pudo hacer la busqueda.');
        }
      })
      .finally(() => {
        if (!control.signal.aborted) {
          this.buscando.set(false);
        }
      });
  }

  /** La clave con la que se reconoce una obra, aunque la titra el titulo. */
  clave(obra: IObraUnificada): string {
    return `${obra.tituloNormalizado}|${obra.autorNormalizado}`;
  }

  /** Cuantas fuentes respondieron, contadas una sola vez por nombre. */
  fuentesTotales(): number {
    const nombres = new Set<string>();
    for (const obra of this.obras()) {
      for (const fuente of obra.fuentes) {
        nombres.add(fuente.nombre);
      }
    }
    return nombres.size;
  }

  trackObra(index: number, obra: IObraUnificada): string {
    return this.clave(obra);
  }
}
