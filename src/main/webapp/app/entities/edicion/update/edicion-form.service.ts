import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IEdicion, NewEdicion } from '../edicion.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IEdicion for edit and NewEdicionFormGroupInput for create.
 */
type EdicionFormGroupInput = IEdicion | PartialWithRequiredKeyOf<NewEdicion>;

type EdicionFormDefaults = Pick<NewEdicion, 'id'>;

type EdicionFormGroupContent = {
  id: FormControl<IEdicion['id'] | NewEdicion['id']>;
  isbn: FormControl<IEdicion['isbn']>;
  editorial: FormControl<IEdicion['editorial']>;
  anioEdicion: FormControl<IEdicion['anioEdicion']>;
  paginas: FormControl<IEdicion['paginas']>;
  idioma: FormControl<IEdicion['idioma']>;
  idRemoto: FormControl<IEdicion['idRemoto']>;
  enlaceLectura: FormControl<IEdicion['enlaceLectura']>;
  formatoLectura: FormControl<IEdicion['formatoLectura']>;
  obra: FormControl<IEdicion['obra']>;
  fuente: FormControl<IEdicion['fuente']>;
};

export type EdicionFormGroup = FormGroup<EdicionFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class EdicionFormService {
  createEdicionFormGroup(edicion?: EdicionFormGroupInput): EdicionFormGroup {
    const edicionRawValue = {
      ...this.getFormDefaults(),
      ...(edicion ?? { id: null }),
    };

    return new FormGroup<EdicionFormGroupContent>({
      id: new FormControl(
        { value: edicionRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      isbn: new FormControl(edicionRawValue.isbn, {
        validators: [Validators.maxLength(20)],
      }),
      editorial: new FormControl(edicionRawValue.editorial, {
        validators: [Validators.maxLength(120)],
      }),
      anioEdicion: new FormControl(edicionRawValue.anioEdicion, {
        validators: [Validators.min(-3000), Validators.max(2200)],
      }),
      paginas: new FormControl(edicionRawValue.paginas, {
        validators: [Validators.min(1), Validators.max(20000)],
      }),
      idioma: new FormControl(edicionRawValue.idioma, {
        validators: [Validators.required],
      }),
      idRemoto: new FormControl(edicionRawValue.idRemoto, {
        validators: [Validators.maxLength(120)],
      }),
      enlaceLectura: new FormControl(edicionRawValue.enlaceLectura, {
        validators: [Validators.maxLength(500)],
      }),
      formatoLectura: new FormControl(edicionRawValue.formatoLectura),
      obra: new FormControl(edicionRawValue.obra, {
        validators: [Validators.required],
      }),
      fuente: new FormControl(edicionRawValue.fuente, {
        validators: [Validators.required],
      }),
    });
  }

  getEdicion(form: EdicionFormGroup): IEdicion | NewEdicion {
    return form.getRawValue();
  }

  resetForm(form: EdicionFormGroup, edicion: EdicionFormGroupInput): void {
    const edicionRawValue = { ...this.getFormDefaults(), ...edicion };
    form.reset({
      ...edicionRawValue,
      id: { value: edicionRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): EdicionFormDefaults {
    return {
      id: null,
    };
  }
}
