import dayjs from 'dayjs/esm';

import { IConsulta, NewConsulta } from './consulta.model';

export const sampleWithRequiredData: IConsulta = {
  id: 32695,
  termino: 'ack',
  ejecutadaEn: dayjs('2023-12-15T18:46'),
  exito: true,
};

export const sampleWithPartialData: IConsulta = {
  id: 11655,
  termino: 'soulful',
  ejecutadaEn: dayjs('2023-12-15T12:44'),
  cantidadTotal: 7762,
  cantidadFusionada: 23918,
  exito: false,
};

export const sampleWithFullData: IConsulta = {
  id: 18682,
  termino: 'populist scientific denitrify',
  ejecutadaEn: dayjs('2023-12-15T18:26'),
  duracionMs: 145845,
  cantidadTotal: 28049,
  cantidadFusionada: 28986,
  exito: true,
};

export const sampleWithNewData: NewConsulta = {
  termino: 'indeed demob shyly',
  ejecutadaEn: dayjs('2023-12-15T11:01'),
  exito: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
