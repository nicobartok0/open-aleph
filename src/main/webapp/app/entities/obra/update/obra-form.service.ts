import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IObra, NewObra } from '../obra.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IObra for edit and NewObraFormGroupInput for create.
 */
type ObraFormGroupInput = IObra | PartialWithRequiredKeyOf<NewObra>;

type ObraFormDefaults = Pick<NewObra, 'id' | 'autors'>;

type ObraFormGroupContent = {
  id: FormControl<IObra['id'] | NewObra['id']>;
  titulo: FormControl<IObra['titulo']>;
  tituloNormalizado: FormControl<IObra['tituloNormalizado']>;
  anioOriginal: FormControl<IObra['anioOriginal']>;
  sinopsis: FormControl<IObra['sinopsis']>;
  portadaUrl: FormControl<IObra['portadaUrl']>;
  autors: FormControl<IObra['autors']>;
};

export type ObraFormGroup = FormGroup<ObraFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ObraFormService {
  createObraFormGroup(obra?: ObraFormGroupInput): ObraFormGroup {
    const obraRawValue = {
      ...this.getFormDefaults(),
      ...(obra ?? { id: null }),
    };

    return new FormGroup<ObraFormGroupContent>({
      id: new FormControl(
        { value: obraRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      titulo: new FormControl(obraRawValue.titulo, {
        validators: [Validators.required, Validators.maxLength(300)],
      }),
      tituloNormalizado: new FormControl(obraRawValue.tituloNormalizado, {
        validators: [Validators.required, Validators.maxLength(300)],
      }),
      anioOriginal: new FormControl(obraRawValue.anioOriginal, {
        validators: [Validators.min(-3000), Validators.max(2200)],
      }),
      sinopsis: new FormControl(obraRawValue.sinopsis, {
        validators: [Validators.maxLength(4000)],
      }),
      portadaUrl: new FormControl(obraRawValue.portadaUrl, {
        validators: [Validators.maxLength(500)],
      }),
      autors: new FormControl(obraRawValue.autors ?? []),
    });
  }

  getObra(form: ObraFormGroup): IObra | NewObra {
    return form.getRawValue();
  }

  resetForm(form: ObraFormGroup, obra: ObraFormGroupInput): void {
    const obraRawValue = { ...this.getFormDefaults(), ...obra };
    form.reset({
      ...obraRawValue,
      id: { value: obraRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ObraFormDefaults {
    return {
      id: null,
      autors: [],
    };
  }
}
