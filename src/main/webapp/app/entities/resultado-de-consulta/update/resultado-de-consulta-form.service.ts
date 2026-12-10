import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IResultadoDeConsulta, NewResultadoDeConsulta } from '../resultado-de-consulta.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IResultadoDeConsulta for edit and NewResultadoDeConsultaFormGroupInput for create.
 */
type ResultadoDeConsultaFormGroupInput = IResultadoDeConsulta | PartialWithRequiredKeyOf<NewResultadoDeConsulta>;

type ResultadoDeConsultaFormDefaults = Pick<NewResultadoDeConsulta, 'id'>;

type ResultadoDeConsultaFormGroupContent = {
  id: FormControl<IResultadoDeConsulta['id'] | NewResultadoDeConsulta['id']>;
  idRemoto: FormControl<IResultadoDeConsulta['idRemoto']>;
  tituloCrudo: FormControl<IResultadoDeConsulta['tituloCrudo']>;
  autorCrudo: FormControl<IResultadoDeConsulta['autorCrudo']>;
  anioCrudo: FormControl<IResultadoDeConsulta['anioCrudo']>;
  puntaje: FormControl<IResultadoDeConsulta['puntaje']>;
  consulta: FormControl<IResultadoDeConsulta['consulta']>;
  fuente: FormControl<IResultadoDeConsulta['fuente']>;
  obra: FormControl<IResultadoDeConsulta['obra']>;
};

export type ResultadoDeConsultaFormGroup = FormGroup<ResultadoDeConsultaFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ResultadoDeConsultaFormService {
  createResultadoDeConsultaFormGroup(resultadoDeConsulta?: ResultadoDeConsultaFormGroupInput): ResultadoDeConsultaFormGroup {
    const resultadoDeConsultaRawValue = {
      ...this.getFormDefaults(),
      ...(resultadoDeConsulta ?? { id: null }),
    };

    return new FormGroup<ResultadoDeConsultaFormGroupContent>({
      id: new FormControl(
        { value: resultadoDeConsultaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      idRemoto: new FormControl(resultadoDeConsultaRawValue.idRemoto, {
        validators: [Validators.required, Validators.maxLength(120)],
      }),
      tituloCrudo: new FormControl(resultadoDeConsultaRawValue.tituloCrudo, {
        validators: [Validators.required, Validators.maxLength(300)],
      }),
      autorCrudo: new FormControl(resultadoDeConsultaRawValue.autorCrudo, {
        validators: [Validators.maxLength(300)],
      }),
      anioCrudo: new FormControl(resultadoDeConsultaRawValue.anioCrudo),
      puntaje: new FormControl(resultadoDeConsultaRawValue.puntaje, {
        validators: [Validators.min(0), Validators.max(1)],
      }),
      consulta: new FormControl(resultadoDeConsultaRawValue.consulta, {
        validators: [Validators.required],
      }),
      fuente: new FormControl(resultadoDeConsultaRawValue.fuente, {
        validators: [Validators.required],
      }),
      obra: new FormControl(resultadoDeConsultaRawValue.obra),
    });
  }

  getResultadoDeConsulta(form: ResultadoDeConsultaFormGroup): IResultadoDeConsulta | NewResultadoDeConsulta {
    return form.getRawValue();
  }

  resetForm(form: ResultadoDeConsultaFormGroup, resultadoDeConsulta: ResultadoDeConsultaFormGroupInput): void {
    const resultadoDeConsultaRawValue = { ...this.getFormDefaults(), ...resultadoDeConsulta };
    form.reset({
      ...resultadoDeConsultaRawValue,
      id: { value: resultadoDeConsultaRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ResultadoDeConsultaFormDefaults {
    return {
      id: null,
    };
  }
}
