import dayjs from 'dayjs/esm';

import { IUser } from 'app/entities/user/user.model';

export interface IConsulta {
  id: number;
  termino?: string | null;
  ejecutadaEn?: dayjs.Dayjs | null;
  duracionMs?: number | null;
  cantidadTotal?: number | null;
  cantidadFusionada?: number | null;
  exito?: boolean | null;
  usuario?: Pick<IUser, 'id' | 'login'> | null;
}

export type NewConsulta = Omit<IConsulta, 'id'> & { id: null };
