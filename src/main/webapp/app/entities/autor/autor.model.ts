import { IObra } from 'app/entities/obra/obra.model';

export interface IAutor {
  id: number;
  nombre?: string | null;
  nombreNormalizado?: string | null;
  anioNacimiento?: number | null;
  anioFallecimiento?: number | null;
  obras?: Pick<IObra, 'id'>[] | null;
}

export type NewAutor = Omit<IAutor, 'id'> & { id: null };
