import { IEdicion } from 'app/entities/edicion/edicion.model';
import { EstadoEjemplar } from 'app/entities/enumerations/estado-ejemplar.model';

export interface IEjemplar {
  id: number;
  codigoBarras?: string | null;
  estado?: keyof typeof EstadoEjemplar | null;
  ubicacion?: string | null;
  edicion?: Pick<IEdicion, 'id'> | null;
}

export type NewEjemplar = Omit<IEjemplar, 'id'> & { id: null };
