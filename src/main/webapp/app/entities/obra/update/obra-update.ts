import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap/tooltip';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { IAutor } from 'app/entities/autor/autor.model';
import { AutorService } from 'app/entities/autor/service/autor.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IObra } from '../obra.model';
import { ObraService } from '../service/obra.service';

import { ObraFormGroup, ObraFormService } from './obra-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-obra-update',
  templateUrl: './obra-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbTooltip],
})
export class ObraUpdate implements OnInit {
  readonly isSaving = signal(false);
  obra: IObra | null = null;

  autorsSharedCollection = signal<IAutor[]>([]);

  protected obraService = inject(ObraService);
  protected obraFormService = inject(ObraFormService);
  protected autorService = inject(AutorService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ObraFormGroup = this.obraFormService.createObraFormGroup();

  compareAutor = (o1: IAutor | null, o2: IAutor | null): boolean => this.autorService.compareAutor(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ obra }) => {
      this.obra = obra;
      if (obra) {
        this.updateForm(obra);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const obra = this.obraFormService.getObra(this.editForm);
    if (obra.id === null) {
      this.subscribeToSaveResponse(this.obraService.create(obra));
    } else {
      this.subscribeToSaveResponse(this.obraService.update(obra));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IObra | null>): void {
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

  protected updateForm(obra: IObra): void {
    this.obra = obra;
    this.obraFormService.resetForm(this.editForm, obra);

    this.autorsSharedCollection.update(autors => this.autorService.addAutorToCollectionIfMissing<IAutor>(autors, ...(obra.autors ?? [])));
  }

  protected loadRelationshipsOptions(): void {
    this.autorService
      .query()
      .pipe(map((res: HttpResponse<IAutor[]>) => res.body ?? []))
      .pipe(map((autors: IAutor[]) => this.autorService.addAutorToCollectionIfMissing<IAutor>(autors, ...(this.obra?.autors ?? []))))
      .subscribe((autors: IAutor[]) => this.autorsSharedCollection.set(autors));
  }
}
