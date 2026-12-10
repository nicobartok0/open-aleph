import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap/tooltip';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize } from 'rxjs';

import { TipoFuente } from 'app/entities/enumerations/tipo-fuente.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IFuente } from '../fuente.model';
import { FuenteService } from '../service/fuente.service';

import { FuenteFormGroup, FuenteFormService } from './fuente-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-fuente-update',
  templateUrl: './fuente-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbTooltip],
})
export class FuenteUpdate implements OnInit {
  readonly isSaving = signal(false);
  fuente: IFuente | null = null;
  tipoFuenteValues = Object.keys(TipoFuente);

  protected fuenteService = inject(FuenteService);
  protected fuenteFormService = inject(FuenteFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: FuenteFormGroup = this.fuenteFormService.createFuenteFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ fuente }) => {
      this.fuente = fuente;
      if (fuente) {
        this.updateForm(fuente);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const fuente = this.fuenteFormService.getFuente(this.editForm);
    if (fuente.id === null) {
      this.subscribeToSaveResponse(this.fuenteService.create(fuente));
    } else {
      this.subscribeToSaveResponse(this.fuenteService.update(fuente));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IFuente | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(fuente: IFuente): void {
    this.fuente = fuente;
    this.fuenteFormService.resetForm(this.editForm, fuente);
  }
}
