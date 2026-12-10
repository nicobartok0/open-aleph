import dayjs from 'dayjs/esm';

import { IPrestamo, NewPrestamo } from './prestamo.model';

export const sampleWithRequiredData: IPrestamo = {
  id: 28024,
  prestadoEn: dayjs('2023-12-15T04:40'),
  venceEn: dayjs('2023-12-14T21:34'),
};

export const sampleWithPartialData: IPrestamo = {
  id: 7136,
  prestadoEn: dayjs('2023-12-15T11:04'),
  venceEn: dayjs('2023-12-15T06:19'),
  devueltoEn: dayjs('2023-12-15T09:57'),
};

export const sampleWithFullData: IPrestamo = {
  id: 30401,
  prestadoEn: dayjs('2023-12-15T05:44'),
  venceEn: dayjs('2023-12-15T15:55'),
  devueltoEn: dayjs('2023-12-15T04:22'),
  notas: 'than reasonable portray',
};

export const sampleWithNewData: NewPrestamo = {
  prestadoEn: dayjs('2023-12-15T03:25'),
  venceEn: dayjs('2023-12-15T13:55'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
