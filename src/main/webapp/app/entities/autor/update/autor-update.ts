import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap/tooltip';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { IObra } from 'app/entities/obra/obra.model';
import { ObraService } from 'app/entities/obra/service/obra.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IAutor } from '../autor.model';
import { AutorService } from '../service/autor.service';

import { AutorFormGroup, AutorFormService } from './autor-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-autor-update',
  templateUrl: './autor-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbTooltip],
})
export class AutorUpdate implements OnInit {
  readonly isSaving = signal(false);
  autor: IAutor | null = null;

  obrasSharedCollection = signal<IObra[]>([]);

  protected autorService = inject(AutorService);
  protected autorFormService = inject(AutorFormService);
  protected obraService = inject(ObraService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: AutorFormGroup = this.autorFormService.createAutorFormGroup();

  compareObra = (o1: IObra | null, o2: IObra | null): boolean => this.obraService.compareObra(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ autor }) => {
      this.autor = autor;
      if (autor) {
        this.updateForm(autor);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const autor = this.autorFormService.getAutor(this.editForm);
    if (autor.id === null) {
      this.subscribeToSaveResponse(this.autorService.create(autor));
    } else {
      this.subscribeToSaveResponse(this.autorService.update(autor));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IAutor | null>): void {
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

  protected updateForm(autor: IAutor): void {
    this.autor = autor;
    this.autorFormService.resetForm(this.editForm, autor);

    this.obrasSharedCollection.update(obras => this.obraService.addObraToCollectionIfMissing<IObra>(obras, ...(autor.obras ?? [])));
  }

  protected loadRelationshipsOptions(): void {
    this.obraService
      .query()
      .pipe(map((res: HttpResponse<IObra[]>) => res.body ?? []))
      .pipe(map((obras: IObra[]) => this.obraService.addObraToCollectionIfMissing<IObra>(obras, ...(this.autor?.obras ?? []))))
      .subscribe((obras: IObra[]) => this.obrasSharedCollection.set(obras));
  }
}
