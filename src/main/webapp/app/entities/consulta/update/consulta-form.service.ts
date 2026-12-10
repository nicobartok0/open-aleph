import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IConsulta, NewConsulta } from '../consulta.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IConsulta for edit and NewConsultaFormGroupInput for create.
 */
type ConsultaFormGroupInput = IConsulta | PartialWithRequiredKeyOf<NewConsulta>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IConsulta | NewConsulta> = Omit<T, 'ejecutadaEn'> & {
  ejecutadaEn?: string | null;
};

type ConsultaFormRawValue = FormValueOf<IConsulta>;

type NewConsultaFormRawValue = FormValueOf<NewConsulta>;

type ConsultaFormDefaults = Pick<NewConsulta, 'id' | 'ejecutadaEn' | 'exito'>;

type ConsultaFormGroupContent = {
  id: FormControl<ConsultaFormRawValue['id'] | NewConsulta['id']>;
  termino: FormControl<ConsultaFormRawValue['termino']>;
  ejecutadaEn: FormControl<ConsultaFormRawValue['ejecutadaEn']>;
  duracionMs: FormControl<ConsultaFormRawValue['duracionMs']>;
  cantidadTotal: FormControl<ConsultaFormRawValue['cantidadTotal']>;
  cantidadFusionada: FormControl<ConsultaFormRawValue['cantidadFusionada']>;
  exito: FormControl<ConsultaFormRawValue['exito']>;
  usuario: FormControl<ConsultaFormRawValue['usuario']>;
};

export type ConsultaFormGroup = FormGroup<ConsultaFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ConsultaFormService {
  createConsultaFormGroup(consulta?: ConsultaFormGroupInput): ConsultaFormGroup {
    const consultaRawValue = this.convertConsultaToConsultaRawValue({
      ...this.getFormDefaults(),
      ...(consulta ?? { id: null }),
    });

    return new FormGroup<ConsultaFormGroupContent>({
      id: new FormControl(
        { value: consultaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      termino: new FormControl(consultaRawValue.termino, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      ejecutadaEn: new FormControl(consultaRawValue.ejecutadaEn, {
        validators: [Validators.required],
      }),
      duracionMs: new FormControl(consultaRawValue.duracionMs, {
        validators: [Validators.min(0), Validators.max(600000)],
      }),
      cantidadTotal: new FormControl(consultaRawValue.cantidadTotal, {
        validators: [Validators.min(0)],
      }),
      cantidadFusionada: new FormControl(consultaRawValue.cantidadFusionada, {
        validators: [Validators.min(0)],
      }),
      exito: new FormControl(consultaRawValue.exito, {
        validators: [Validators.required],
      }),
      usuario: new FormControl(consultaRawValue.usuario),
    });
  }

  getConsulta(form: ConsultaFormGroup): IConsulta | NewConsulta {
    return this.convertConsultaRawValueToConsulta(form.getRawValue());
  }

  resetForm(form: ConsultaFormGroup, consulta: ConsultaFormGroupInput): void {
    const consultaRawValue = this.convertConsultaToConsultaRawValue({ ...this.getFormDefaults(), ...consulta });
    form.reset({
      ...consultaRawValue,
      id: { value: consultaRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ConsultaFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      ejecutadaEn: currentTime,
      exito: false,
    };
  }

  private convertConsultaRawValueToConsulta(rawConsulta: ConsultaFormRawValue | NewConsultaFormRawValue): IConsulta | NewConsulta {
    return {
      ...rawConsulta,
      ejecutadaEn: dayjs(rawConsulta.ejecutadaEn, DATE_TIME_FORMAT),
    };
  }

  private convertConsultaToConsultaRawValue(
    consulta: IConsulta | (Partial<NewConsulta> & ConsultaFormDefaults),
  ): ConsultaFormRawValue | PartialWithRequiredKeyOf<NewConsultaFormRawValue> {
    return {
      ...consulta,
      ejecutadaEn: consulta.ejecutadaEn ? consulta.ejecutadaEn.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
