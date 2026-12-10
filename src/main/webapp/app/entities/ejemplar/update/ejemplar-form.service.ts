import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IEjemplar, NewEjemplar } from '../ejemplar.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IEjemplar for edit and NewEjemplarFormGroupInput for create.
 */
type EjemplarFormGroupInput = IEjemplar | PartialWithRequiredKeyOf<NewEjemplar>;

type EjemplarFormDefaults = Pick<NewEjemplar, 'id'>;

type EjemplarFormGroupContent = {
  id: FormControl<IEjemplar['id'] | NewEjemplar['id']>;
  codigoBarras: FormControl<IEjemplar['codigoBarras']>;
  estado: FormControl<IEjemplar['estado']>;
  ubicacion: FormControl<IEjemplar['ubicacion']>;
  edicion: FormControl<IEjemplar['edicion']>;
};

export type EjemplarFormGroup = FormGroup<EjemplarFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class EjemplarFormService {
  createEjemplarFormGroup(ejemplar?: EjemplarFormGroupInput): EjemplarFormGroup {
    const ejemplarRawValue = {
      ...this.getFormDefaults(),
      ...(ejemplar ?? { id: null }),
    };

    return new FormGroup<EjemplarFormGroupContent>({
      id: new FormControl(
        { value: ejemplarRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      codigoBarras: new FormControl(ejemplarRawValue.codigoBarras, {
        validators: [Validators.required, Validators.maxLength(40)],
      }),
      estado: new FormControl(ejemplarRawValue.estado, {
        validators: [Validators.required],
      }),
      ubicacion: new FormControl(ejemplarRawValue.ubicacion, {
        validators: [Validators.required, Validators.maxLength(80)],
      }),
      edicion: new FormControl(ejemplarRawValue.edicion, {
        validators: [Validators.required],
      }),
    });
  }

  getEjemplar(form: EjemplarFormGroup): IEjemplar | NewEjemplar {
    return form.getRawValue();
  }

  resetForm(form: EjemplarFormGroup, ejemplar: EjemplarFormGroupInput): void {
    const ejemplarRawValue = { ...this.getFormDefaults(), ...ejemplar };
    form.reset({
      ...ejemplarRawValue,
      id: { value: ejemplarRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): EjemplarFormDefaults {
    return {
      id: null,
    };
  }
}
