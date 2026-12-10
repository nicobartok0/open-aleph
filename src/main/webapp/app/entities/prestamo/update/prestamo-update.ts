import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap/tooltip';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { IEjemplar } from 'app/entities/ejemplar/ejemplar.model';
import { EjemplarService } from 'app/entities/ejemplar/service/ejemplar.service';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IPrestamo } from '../prestamo.model';
import { PrestamoService } from '../service/prestamo.service';

import { PrestamoFormGroup, PrestamoFormService } from './prestamo-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-prestamo-update',
  templateUrl: './prestamo-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbTooltip],
})
export class PrestamoUpdate implements OnInit {
  readonly isSaving = signal(false);
  prestamo: IPrestamo | null = null;

  ejemplarsSharedCollection = signal<IEjemplar[]>([]);
  usersSharedCollection = signal<IUser[]>([]);

  protected prestamoService = inject(PrestamoService);
  protected prestamoFormService = inject(PrestamoFormService);
  protected ejemplarService = inject(EjemplarService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: PrestamoFormGroup = this.prestamoFormService.createPrestamoFormGroup();

  compareEjemplar = (o1: IEjemplar | null, o2: IEjemplar | null): boolean => this.ejemplarService.compareEjemplar(o1, o2);

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ prestamo }) => {
      this.prestamo = prestamo;
      if (prestamo) {
        this.updateForm(prestamo);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const prestamo = this.prestamoFormService.getPrestamo(this.editForm);
    if (prestamo.id === null) {
      this.subscribeToSaveResponse(this.prestamoService.create(prestamo));
    } else {
      this.subscribeToSaveResponse(this.prestamoService.update(prestamo));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IPrestamo | null>): void {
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

  protected updateForm(prestamo: IPrestamo): void {
    this.prestamo = prestamo;
    this.prestamoFormService.resetForm(this.editForm, prestamo);

    this.ejemplarsSharedCollection.update(ejemplars =>
      this.ejemplarService.addEjemplarToCollectionIfMissing<IEjemplar>(ejemplars, prestamo.ejemplar),
    );
    this.usersSharedCollection.update(users => this.userService.addUserToCollectionIfMissing<IUser>(users, prestamo.usuario));
  }

  protected loadRelationshipsOptions(): void {
    this.ejemplarService
      .query()
      .pipe(map((res: HttpResponse<IEjemplar[]>) => res.body ?? []))
      .pipe(
        map((ejemplars: IEjemplar[]) =>
          this.ejemplarService.addEjemplarToCollectionIfMissing<IEjemplar>(ejemplars, this.prestamo?.ejemplar),
        ),
      )
      .subscribe((ejemplars: IEjemplar[]) => this.ejemplarsSharedCollection.set(ejemplars));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.prestamo?.usuario)))
      .subscribe((users: IUser[]) => this.usersSharedCollection.set(users));
  }
}
