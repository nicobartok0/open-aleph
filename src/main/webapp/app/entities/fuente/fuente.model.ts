import { TipoFuente } from 'app/entities/enumerations/tipo-fuente.model';

export interface IFuente {
  id: number;
  nombre?: string | null;
  tipo?: keyof typeof TipoFuente | null;
  apiUrl?: string | null;
  activa?: boolean | null;
  timeoutMs?: number | null;
}

export type NewFuente = Omit<IFuente, 'id'> & { id: null };
