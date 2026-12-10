import { IObra, NewObra } from './obra.model';

export const sampleWithRequiredData: IObra = {
  id: 6585,
  titulo: 'plump',
  tituloNormalizado: 'book',
};

export const sampleWithPartialData: IObra = {
  id: 30543,
  titulo: 'turret livid likely',
  tituloNormalizado: 'honestly',
  portadaUrl: 'heighten',
};

export const sampleWithFullData: IObra = {
  id: 14293,
  titulo: 'unless radiant',
  tituloNormalizado: 'amongst train',
  anioOriginal: 2008,
  sinopsis: 'home ah finally',
  portadaUrl: 'unlike',
};

export const sampleWithNewData: NewObra = {
  titulo: 'phew',
  tituloNormalizado: 'ultimately ha ceramics',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
