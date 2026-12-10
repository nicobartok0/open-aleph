import { FormatoLectura } from 'app/entities/enumerations/formato-lectura.model';
import { Idioma } from 'app/entities/enumerations/idioma.model';
import { IFuente } from 'app/entities/fuente/fuente.model';
import { IObra } from 'app/entities/obra/obra.model';

export interface IEdicion {
  id: number;
  isbn?: string | null;
  editorial?: string | null;
  anioEdicion?: number | null;
  paginas?: number | null;
  idioma?: keyof typeof Idioma | null;
  idRemoto?: string | null;
  enlaceLectura?: string | null;
  formatoLectura?: keyof typeof FormatoLectura | null;
  obra?: Pick<IObra, 'id' | 'titulo'> | null;
  fuente?: Pick<IFuente, 'id' | 'nombre'> | null;
}

export type NewEdicion = Omit<IEdicion, 'id'> & { id: null };
