/** De que fuente vino una de las apariciones de una obra. */
export interface IFuenteEncontrada {
  nombre: string;
  idRemoto: string | null;
  puntaje: number | null;
}

/** Una obra ya unificada, con las fuentes de las que vino. */
export interface IObraUnificada {
  titulo: string;
  tituloNormalizado: string;
  autor: string | null;
  autorNormalizado: string;
  anio: number | null;
  portadaUrl: string | null;
  fuentes: IFuenteEncontrada[];
}
