import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IFuente, NewFuente } from '../fuente.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IFuente for edit and NewFuenteFormGroupInput for create.
 */
type FuenteFormGroupInput = IFuente | PartialWithRequiredKeyOf<NewFuente>;

type FuenteFormDefaults = Pick<NewFuente, 'id' | 'activa'>;

type FuenteFormGroupContent = {
  id: FormControl<IFuente['id'] | NewFuente['id']>;
  nombre: FormControl<IFuente['nombre']>;
  tipo: FormControl<IFuente['tipo']>;
  apiUrl: FormControl<IFuente['apiUrl']>;
  activa: FormControl<IFuente['activa']>;
  timeoutMs: FormControl<IFuente['timeoutMs']>;
};

export type FuenteFormGroup = FormGroup<FuenteFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class FuenteFormService {
  createFuenteFormGroup(fuente?: FuenteFormGroupInput): FuenteFormGroup {
    const fuenteRawValue = {
      ...this.getFormDefaults(),
      ...(fuente ?? { id: null }),
    };

    return new FormGroup<FuenteFormGroupContent>({
      id: new FormControl(
        { value: fuenteRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      nombre: new FormControl(fuenteRawValue.nombre, {
        validators: [Validators.required, Validators.maxLength(60)],
      }),
      tipo: new FormControl(fuenteRawValue.tipo, {
        validators: [Validators.required],
      }),
      apiUrl: new FormControl(fuenteRawValue.apiUrl, {
        validators: [Validators.maxLength(500)],
      }),
      activa: new FormControl(fuenteRawValue.activa, {
        validators: [Validators.required],
      }),
      timeoutMs: new FormControl(fuenteRawValue.timeoutMs, {
        validators: [Validators.min(500), Validators.max(30000)],
      }),
    });
  }

  getFuente(form: FuenteFormGroup): IFuente | NewFuente {
    return form.getRawValue();
  }

  resetForm(form: FuenteFormGroup, fuente: FuenteFormGroupInput): void {
    const fuenteRawValue = { ...this.getFormDefaults(), ...fuente };
    form.reset({
      ...fuenteRawValue,
      id: { value: fuenteRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): FuenteFormDefaults {
    return {
      id: null,
      activa: false,
    };
  }
}
