import { IFuente, NewFuente } from './fuente.model';

export const sampleWithRequiredData: IFuente = {
  id: 18685,
  nombre: 'unto',
  tipo: 'OPEN_LIBRARY',
  activa: true,
};

export const sampleWithPartialData: IFuente = {
  id: 14129,
  nombre: 'marksman satisfy',
  tipo: 'INTERNET_ARCHIVE',
  activa: true,
  timeoutMs: 25044,
};

export const sampleWithFullData: IFuente = {
  id: 26270,
  nombre: 'beneath',
  tipo: 'OPEN_ALEPH',
  apiUrl: 'pfft consequently by',
  activa: false,
  timeoutMs: 12809,
};

export const sampleWithNewData: NewFuente = {
  nombre: 'bug yum',
  tipo: 'APPLE_BOOKS',
  activa: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
