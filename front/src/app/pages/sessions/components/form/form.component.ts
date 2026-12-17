import { CommonModule } from '@angular/common';
import { Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  FormBuilder,
  FormControl,
  FormGroup,
  Validators
} from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { Session } from '../../../../core/models/session.interface';
import { SessionRequest } from '../../../../core/models/sessionRequest.interface';
import { SessionService } from '../../../../core/service/session.service';
import { TeacherService } from '../../../../core/service/teacher.service';
import { SessionApiService } from '../../../../core/service/session-api.service';
import { MaterialModule } from '../../../../shared/material.module';

@Component({
  selector: 'app-form',
  imports: [CommonModule, MaterialModule, RouterLink],
  templateUrl: './form.component.html',
  styleUrls: ['./form.component.scss']
})
export class FormComponent implements OnInit {

  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);
  private readonly matSnackBar = inject(MatSnackBar);
  private readonly sessionApiService = inject(SessionApiService);
  private readonly sessionService = inject(SessionService);
  private readonly teacherService = inject(TeacherService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  public onUpdate = false;
  public isSubmitting = false;

  public sessionForm: FormGroup<{
    name: FormControl<string>;
    date: FormControl<string>;
    teacher_id: FormControl<number | null>;
    description: FormControl<string>;
  }> | undefined;

  public readonly teachers$ = this.teacherService.all();

  private id: string | null = null;

  public ngOnInit(): void {
    const user = this.sessionService.sessionInformation;

    if (!user?.admin) {
      this.navigateToSessions();
      return;
    }

    this.id = this.route.snapshot.paramMap.get('id');
    this.onUpdate = this.id !== null;

    if (this.id !== null) {
      this.sessionApiService.detail(this.id)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe({
          next: (session: Session): void => {
            this.initForm(session);
          },
          error: (): void => {
            this.showError('Unable to load the session.');
            this.navigateToSessions();
          }
        });
    } else {
      this.initForm();
    }
  }

  public submit(): void {
    if (
      !this.sessionForm ||
      this.sessionForm.invalid ||
      this.isSubmitting ||
      !this.sessionService.sessionInformation?.admin
    ) {
      return;
    }

    const formValue = this.sessionForm.getRawValue();

    if (formValue.teacher_id === null) {
      return;
    }

    const session: SessionRequest = {
      name: formValue.name,
      date: formValue.date,
      teacher_id: formValue.teacher_id,
      description: formValue.description
    };

    this.isSubmitting = true;

    const request$ = this.id !== null
      ? this.sessionApiService.update(this.id, session)
      : this.sessionApiService.create(session);

    request$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (): void => {
          this.isSubmitting = false;

          this.exitPage(
            this.onUpdate
              ? 'Session updated !'
              : 'Session created !'
          );
        },
        error: (): void => {
          this.isSubmitting = false;
          this.showError('Unable to save the session.');
        }
      });
  }

  private initForm(session?: Session): void {
    this.sessionForm = this.fb.group({
      name: this.fb.nonNullable.control(
        session?.name ?? '',
        [
          Validators.required,
          Validators.maxLength(50),
          Validators.pattern(/\S/)
        ]
      ),

      date: this.fb.nonNullable.control(
        session?.date.slice(0, 10) ?? '',
        [Validators.required]
      ),

      teacher_id: this.fb.control<number | null>(
        session?.teacher_id ?? null,
        [
          Validators.required,
          Validators.min(1)
        ]
      ),

      description: this.fb.nonNullable.control(
        session?.description ?? '',
        [
          Validators.required,
          Validators.maxLength(2500),
          Validators.pattern(/\S/)
        ]
      )
    });
  }

  private exitPage(message: string): void {
    this.matSnackBar.open(
      message,
      'Close',
      { duration: 3000 }
    );

    this.navigateToSessions();
  }

  private navigateToSessions(): void {
    this.router.navigate(['/sessions'])
      .catch((error: unknown) => {
        console.error('Navigation failed', error);
      });
  }

  private showError(message: string): void {
    this.matSnackBar.open(
      message,
      'Close',
      { duration: 3000 }
    );
  }
}
