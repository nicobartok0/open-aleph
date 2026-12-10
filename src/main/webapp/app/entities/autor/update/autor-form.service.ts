import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IAutor, NewAutor } from '../autor.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAutor for edit and NewAutorFormGroupInput for create.
 */
type AutorFormGroupInput = IAutor | PartialWithRequiredKeyOf<NewAutor>;

type AutorFormDefaults = Pick<NewAutor, 'id' | 'obras'>;

type AutorFormGroupContent = {
  id: FormControl<IAutor['id'] | NewAutor['id']>;
  nombre: FormControl<IAutor['nombre']>;
  nombreNormalizado: FormControl<IAutor['nombreNormalizado']>;
  anioNacimiento: FormControl<IAutor['anioNacimiento']>;
  anioFallecimiento: FormControl<IAutor['anioFallecimiento']>;
  obras: FormControl<IAutor['obras']>;
};

export type AutorFormGroup = FormGroup<AutorFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AutorFormService {
  createAutorFormGroup(autor?: AutorFormGroupInput): AutorFormGroup {
    const autorRawValue = {
      ...this.getFormDefaults(),
      ...(autor ?? { id: null }),
    };

    return new FormGroup<AutorFormGroupContent>({
      id: new FormControl(
        { value: autorRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      nombre: new FormControl(autorRawValue.nombre, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      nombreNormalizado: new FormControl(autorRawValue.nombreNormalizado, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      anioNacimiento: new FormControl(autorRawValue.anioNacimiento, {
        validators: [Validators.min(-3000), Validators.max(2200)],
      }),
      anioFallecimiento: new FormControl(autorRawValue.anioFallecimiento, {
        validators: [Validators.min(-3000), Validators.max(2200)],
      }),
      obras: new FormControl(autorRawValue.obras ?? []),
    });
  }

  getAutor(form: AutorFormGroup): IAutor | NewAutor {
    return form.getRawValue();
  }

  resetForm(form: AutorFormGroup, autor: AutorFormGroupInput): void {
    const autorRawValue = { ...this.getFormDefaults(), ...autor };
    form.reset({
      ...autorRawValue,
      id: { value: autorRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): AutorFormDefaults {
    return {
      id: null,
      obras: [],
    };
  }
}
