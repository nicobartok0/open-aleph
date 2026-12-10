import dayjs from 'dayjs/esm';

import { IEjemplar } from 'app/entities/ejemplar/ejemplar.model';
import { IUser } from 'app/entities/user/user.model';

export interface IPrestamo {
  id: number;
  prestadoEn?: dayjs.Dayjs | null;
  venceEn?: dayjs.Dayjs | null;
  devueltoEn?: dayjs.Dayjs | null;
  notas?: string | null;
  ejemplar?: Pick<IEjemplar, 'id' | 'codigoBarras'> | null;
  usuario?: Pick<IUser, 'id' | 'login'> | null;
}

export type NewPrestamo = Omit<IPrestamo, 'id'> & { id: null };
