import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { BusquedaService } from './busqueda.service';
import { PwaService } from '../pwa.service';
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
export class Busqueda implements OnInit {
  /** Donde se recuerda la ultima busqueda hecha en el portal. */
  static readonly ULTIMA_BUSQUEDA = 'open-aleph-ultima-busqueda';

  readonly termino = signal('');
  readonly obras = signal<IObraUnificada[]>([]);
  readonly buscando = signal(false);
  readonly error = signal<string | null>(null);

  private readonly busquedaService = inject(BusquedaService);
  private readonly pwaService = inject(PwaService);
  private readonly indice = new Map<string, IObraUnificada>();
  private control: AbortController | null = null;

  ngOnInit(): void {
    // El service worker hace que el portal se pueda instalar y siga funcionando
    // sin conexion (spec 003).
    this.pwaService.registrar();

    // La ultima busqueda se recuerda, para poder volver a ella al abrir el
    // portal. Sin conexion, la respuesta la saca de la cache del service worker.
    const ultima = localStorage.getItem(Busqueda.ULTIMA_BUSQUEDA);
    if (ultima) {
      this.termino.set(ultima);
      this.buscar();
    }
  }

  buscar(): void {
    const termino = this.termino().trim();
    if (!termino) {
      return;
    }

    this.control?.abort();
    const control = new AbortController();
    this.control = control;

    localStorage.setItem(Busqueda.ULTIMA_BUSQUEDA, termino);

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
          // tambien: se le suman las fuentes y se queda en su lugar.
          const clave = this.clave(obra);
          this.indice.set(clave, this.unir(this.indice.get(clave), obra));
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

  /**
   * Junta dos apariciones de la misma obra: le suma las fuentes que todavia no
   * tenia, se queda con el anio mas bajo y con la portada que ya tenia.
   */
  unir(anterior: IObraUnificada | undefined, nueva: IObraUnificada): IObraUnificada {
    if (!anterior) {
      return nueva;
    }
    const fuentes = [...anterior.fuentes];
    for (const fuente of nueva.fuentes) {
      if (!fuentes.some(f => f.nombre === fuente.nombre)) {
        fuentes.push(fuente);
      }
    }
    const anio = anterior.anio !== null && nueva.anio !== null ? Math.min(anterior.anio, nueva.anio) : (anterior.anio ?? nueva.anio);
    return {
      ...nueva,
      titulo: anterior.titulo || nueva.titulo,
      anio,
      portadaUrl: anterior.portadaUrl ?? nueva.portadaUrl,
      fuentes,
    };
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
