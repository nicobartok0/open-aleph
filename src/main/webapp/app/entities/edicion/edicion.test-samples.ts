import { IEdicion, NewEdicion } from './edicion.model';

export const sampleWithRequiredData: IEdicion = {
  id: 29822,
  idioma: 'DE',
};

export const sampleWithPartialData: IEdicion = {
  id: 29957,
  isbn: 'phooey nicely divert',
  paginas: 1157,
  idioma: 'PT',
  idRemoto: 'usefully wherever maintainer',
  enlaceLectura: 'geez faithfully',
};

export const sampleWithFullData: IEdicion = {
  id: 32320,
  isbn: 'nifty fast',
  editorial: 'even inside than',
  anioEdicion: -2650,
  paginas: 9244,
  idioma: 'FR',
  idRemoto: 'that',
  enlaceLectura: 'upset aha',
  formatoLectura: 'EPUB',
};

export const sampleWithNewData: NewEdicion = {
  idioma: 'OTRO',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
