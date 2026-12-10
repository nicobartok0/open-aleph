import { IAutor } from 'app/entities/autor/autor.model';

export interface IObra {
  id: number;
  titulo?: string | null;
  tituloNormalizado?: string | null;
  anioOriginal?: number | null;
  sinopsis?: string | null;
  portadaUrl?: string | null;
  autors?: Pick<IAutor, 'id' | 'nombre'>[] | null;
}

export type NewObra = Omit<IObra, 'id'> & { id: null };
