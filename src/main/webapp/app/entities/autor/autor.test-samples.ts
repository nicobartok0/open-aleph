import { IAutor, NewAutor } from './autor.model';

export const sampleWithRequiredData: IAutor = {
  id: 30808,
  nombre: 'corrupt coolly ah',
  nombreNormalizado: 'married pastel formal',
};

export const sampleWithPartialData: IAutor = {
  id: 31400,
  nombre: 'obscure verve',
  nombreNormalizado: 'natural uh-huh',
};

export const sampleWithFullData: IAutor = {
  id: 8309,
  nombre: 'ugh though',
  nombreNormalizado: 'closely moral meh',
  anioNacimiento: 1859,
  anioFallecimiento: 52,
};

export const sampleWithNewData: NewAutor = {
  nombre: 'lotion',
  nombreNormalizado: 'flashy gallivant unwelcome',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
