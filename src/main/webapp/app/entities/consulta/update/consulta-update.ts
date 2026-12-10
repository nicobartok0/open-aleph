import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap/tooltip';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IConsulta } from '../consulta.model';
import { ConsultaService } from '../service/consulta.service';

import { ConsultaFormGroup, ConsultaFormService } from './consulta-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-consulta-update',
  templateUrl: './consulta-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbTooltip],
})
export class ConsultaUpdate implements OnInit {
  readonly isSaving = signal(false);
  consulta: IConsulta | null = null;

  usersSharedCollection = signal<IUser[]>([]);

  protected consultaService = inject(ConsultaService);
  protected consultaFormService = inject(ConsultaFormService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ConsultaFormGroup = this.consultaFormService.createConsultaFormGroup();

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ consulta }) => {
      this.consulta = consulta;
      if (consulta) {
        this.updateForm(consulta);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const consulta = this.consultaFormService.getConsulta(this.editForm);
    if (consulta.id === null) {
      this.subscribeToSaveResponse(this.consultaService.create(consulta));
    } else {
      this.subscribeToSaveResponse(this.consultaService.update(consulta));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IConsulta | null>): void {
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

  protected updateForm(consulta: IConsulta): void {
    this.consulta = consulta;
    this.consultaFormService.resetForm(this.editForm, consulta);

    this.usersSharedCollection.update(users => this.userService.addUserToCollectionIfMissing<IUser>(users, consulta.usuario));
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.consulta?.usuario)))
      .subscribe((users: IUser[]) => this.usersSharedCollection.set(users));
  }
}
