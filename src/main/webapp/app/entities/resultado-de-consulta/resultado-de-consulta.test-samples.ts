import { IResultadoDeConsulta, NewResultadoDeConsulta } from './resultado-de-consulta.model';

export const sampleWithRequiredData: IResultadoDeConsulta = {
  id: 6500,
  idRemoto: 'furiously sweetly pivot',
  tituloCrudo: 'lone duh incline',
};

export const sampleWithPartialData: IResultadoDeConsulta = {
  id: 4047,
  idRemoto: 'tarry',
  tituloCrudo: 'right reckless inferior',
  autorCrudo: 'shore fondly',
  anioCrudo: 25233,
  puntaje: 0.21,
};

export const sampleWithFullData: IResultadoDeConsulta = {
  id: 29048,
  idRemoto: 'brandish',
  tituloCrudo: 'version',
  autorCrudo: 'sock',
  anioCrudo: 23685,
  puntaje: 0.46,
};

export const sampleWithNewData: NewResultadoDeConsulta = {
  idRemoto: 'which how whereas',
  tituloCrudo: 'psst aha into',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
