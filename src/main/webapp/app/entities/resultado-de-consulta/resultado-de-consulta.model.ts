import { IConsulta } from 'app/entities/consulta/consulta.model';
import { IFuente } from 'app/entities/fuente/fuente.model';
import { IObra } from 'app/entities/obra/obra.model';

export interface IResultadoDeConsulta {
  id: number;
  idRemoto?: string | null;
  tituloCrudo?: string | null;
  autorCrudo?: string | null;
  anioCrudo?: number | null;
  puntaje?: number | null;
  consulta?: Pick<IConsulta, 'id' | 'termino'> | null;
  fuente?: Pick<IFuente, 'id' | 'nombre'> | null;
  obra?: Pick<IObra, 'id' | 'titulo'> | null;
}

export type NewResultadoDeConsulta = Omit<IResultadoDeConsulta, 'id'> & { id: null };
