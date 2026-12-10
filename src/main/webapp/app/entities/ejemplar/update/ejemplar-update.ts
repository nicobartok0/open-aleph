import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap/tooltip';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { IEdicion } from 'app/entities/edicion/edicion.model';
import { EdicionService } from 'app/entities/edicion/service/edicion.service';
import { EstadoEjemplar } from 'app/entities/enumerations/estado-ejemplar.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IEjemplar } from '../ejemplar.model';
import { EjemplarService } from '../service/ejemplar.service';

import { EjemplarFormGroup, EjemplarFormService } from './ejemplar-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-ejemplar-update',
  templateUrl: './ejemplar-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbTooltip],
})
export class EjemplarUpdate implements OnInit {
  readonly isSaving = signal(false);
  ejemplar: IEjemplar | null = null;
  estadoEjemplarValues = Object.keys(EstadoEjemplar);

  edicionsSharedCollection = signal<IEdicion[]>([]);

  protected ejemplarService = inject(EjemplarService);
  protected ejemplarFormService = inject(EjemplarFormService);
  protected edicionService = inject(EdicionService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: EjemplarFormGroup = this.ejemplarFormService.createEjemplarFormGroup();

  compareEdicion = (o1: IEdicion | null, o2: IEdicion | null): boolean => this.edicionService.compareEdicion(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ ejemplar }) => {
      this.ejemplar = ejemplar;
      if (ejemplar) {
        this.updateForm(ejemplar);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const ejemplar = this.ejemplarFormService.getEjemplar(this.editForm);
    if (ejemplar.id === null) {
      this.subscribeToSaveResponse(this.ejemplarService.create(ejemplar));
    } else {
      this.subscribeToSaveResponse(this.ejemplarService.update(ejemplar));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IEjemplar | null>): void {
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

  protected updateForm(ejemplar: IEjemplar): void {
    this.ejemplar = ejemplar;
    this.ejemplarFormService.resetForm(this.editForm, ejemplar);

    this.edicionsSharedCollection.update(edicions =>
      this.edicionService.addEdicionToCollectionIfMissing<IEdicion>(edicions, ejemplar.edicion),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.edicionService
      .query()
      .pipe(map((res: HttpResponse<IEdicion[]>) => res.body ?? []))
      .pipe(map((edicions: IEdicion[]) => this.edicionService.addEdicionToCollectionIfMissing<IEdicion>(edicions, this.ejemplar?.edicion)))
      .subscribe((edicions: IEdicion[]) => this.edicionsSharedCollection.set(edicions));
  }
}
