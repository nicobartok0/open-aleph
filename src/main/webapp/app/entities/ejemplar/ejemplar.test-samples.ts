import { IEjemplar, NewEjemplar } from './ejemplar.model';

export const sampleWithRequiredData: IEjemplar = {
  id: 29234,
  codigoBarras: 'meh intellect boldly',
  estado: 'RESERVADO',
  ubicacion: 'while',
};

export const sampleWithPartialData: IEjemplar = {
  id: 22326,
  codigoBarras: 'embossing heartbeat smuggle',
  estado: 'DISPONIBLE',
  ubicacion: 'encode corny',
};

export const sampleWithFullData: IEjemplar = {
  id: 17731,
  codigoBarras: 'form gah typeface',
  estado: 'DISPONIBLE',
  ubicacion: 'jubilant cute couch',
};

export const sampleWithNewData: NewEjemplar = {
  codigoBarras: 'ick as',
  estado: 'DESTRUIDO',
  ubicacion: 'against tenderly made-up',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
