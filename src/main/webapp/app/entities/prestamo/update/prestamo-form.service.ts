import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IPrestamo, NewPrestamo } from '../prestamo.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IPrestamo for edit and NewPrestamoFormGroupInput for create.
 */
type PrestamoFormGroupInput = IPrestamo | PartialWithRequiredKeyOf<NewPrestamo>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IPrestamo | NewPrestamo> = Omit<T, 'prestadoEn' | 'venceEn' | 'devueltoEn'> & {
  prestadoEn?: string | null;
  venceEn?: string | null;
  devueltoEn?: string | null;
};

type PrestamoFormRawValue = FormValueOf<IPrestamo>;

type NewPrestamoFormRawValue = FormValueOf<NewPrestamo>;

type PrestamoFormDefaults = Pick<NewPrestamo, 'id' | 'prestadoEn' | 'venceEn' | 'devueltoEn'>;

type PrestamoFormGroupContent = {
  id: FormControl<PrestamoFormRawValue['id'] | NewPrestamo['id']>;
  prestadoEn: FormControl<PrestamoFormRawValue['prestadoEn']>;
  venceEn: FormControl<PrestamoFormRawValue['venceEn']>;
  devueltoEn: FormControl<PrestamoFormRawValue['devueltoEn']>;
  notas: FormControl<PrestamoFormRawValue['notas']>;
  ejemplar: FormControl<PrestamoFormRawValue['ejemplar']>;
  usuario: FormControl<PrestamoFormRawValue['usuario']>;
};

export type PrestamoFormGroup = FormGroup<PrestamoFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class PrestamoFormService {
  createPrestamoFormGroup(prestamo?: PrestamoFormGroupInput): PrestamoFormGroup {
    const prestamoRawValue = this.convertPrestamoToPrestamoRawValue({
      ...this.getFormDefaults(),
      ...(prestamo ?? { id: null }),
    });

    return new FormGroup<PrestamoFormGroupContent>({
      id: new FormControl(
        { value: prestamoRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      prestadoEn: new FormControl(prestamoRawValue.prestadoEn, {
        validators: [Validators.required],
      }),
      venceEn: new FormControl(prestamoRawValue.venceEn, {
        validators: [Validators.required],
      }),
      devueltoEn: new FormControl(prestamoRawValue.devueltoEn),
      notas: new FormControl(prestamoRawValue.notas, {
        validators: [Validators.maxLength(500)],
      }),
      ejemplar: new FormControl(prestamoRawValue.ejemplar, {
        validators: [Validators.required],
      }),
      usuario: new FormControl(prestamoRawValue.usuario, {
        validators: [Validators.required],
      }),
    });
  }

  getPrestamo(form: PrestamoFormGroup): IPrestamo | NewPrestamo {
    return this.convertPrestamoRawValueToPrestamo(form.getRawValue());
  }

  resetForm(form: PrestamoFormGroup, prestamo: PrestamoFormGroupInput): void {
    const prestamoRawValue = this.convertPrestamoToPrestamoRawValue({ ...this.getFormDefaults(), ...prestamo });
    form.reset({
      ...prestamoRawValue,
      id: { value: prestamoRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): PrestamoFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      prestadoEn: currentTime,
      venceEn: currentTime,
      devueltoEn: currentTime,
    };
  }

  private convertPrestamoRawValueToPrestamo(rawPrestamo: PrestamoFormRawValue | NewPrestamoFormRawValue): IPrestamo | NewPrestamo {
    return {
      ...rawPrestamo,
      prestadoEn: dayjs(rawPrestamo.prestadoEn, DATE_TIME_FORMAT),
      venceEn: dayjs(rawPrestamo.venceEn, DATE_TIME_FORMAT),
      devueltoEn: dayjs(rawPrestamo.devueltoEn, DATE_TIME_FORMAT),
    };
  }

  private convertPrestamoToPrestamoRawValue(
    prestamo: IPrestamo | (Partial<NewPrestamo> & PrestamoFormDefaults),
  ): PrestamoFormRawValue | PartialWithRequiredKeyOf<NewPrestamoFormRawValue> {
    return {
      ...prestamo,
      prestadoEn: prestamo.prestadoEn ? prestamo.prestadoEn.format(DATE_TIME_FORMAT) : undefined,
      venceEn: prestamo.venceEn ? prestamo.venceEn.format(DATE_TIME_FORMAT) : undefined,
      devueltoEn: prestamo.devueltoEn ? prestamo.devueltoEn.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
