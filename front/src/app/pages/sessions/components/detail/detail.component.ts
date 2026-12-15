import { Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, Router } from '@angular/router';
import { switchMap, tap } from 'rxjs';

import { Teacher } from '../../../../core/models/teacher.interface';
import { Session } from '../../../../core/models/session.interface';
import { SessionService } from '../../../../core/service/session.service';
import { TeacherService } from '../../../../core/service/teacher.service';
import { SessionApiService } from '../../../../core/service/session-api.service';
import { MaterialModule } from '../../../../shared/material.module';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-detail',
  imports: [CommonModule, MaterialModule],
  templateUrl: './detail.component.html',
  styleUrls: ['./detail.component.scss']
})
export class DetailComponent implements OnInit {

  private readonly route = inject(ActivatedRoute);
  private readonly sessionService = inject(SessionService);
  private readonly sessionApiService = inject(SessionApiService);
  private readonly teacherService = inject(TeacherService);
  private readonly matSnackBar = inject(MatSnackBar);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  public session: Session | undefined;
  public teacher: Teacher | undefined;
  public isParticipate = false;
  public isAdmin = false;

  public sessionId = '';
  public userId = '';

  public ngOnInit(): void {
    const sessionId = this.route.snapshot.paramMap.get('id');
    const user = this.sessionService.sessionInformation;

    if (!sessionId || !user) {
      this.navigateToSessions();
      return;
    }

    this.sessionId = sessionId;
    this.userId = user.id.toString();
    this.isAdmin = user.admin;

    this.fetchSession();
  }

  public back(): void {
    window.history.back();
  }

  public delete(): void {
    if (!this.isAdmin || !this.sessionId) {
      return;
    }

    this.sessionApiService
      .delete(this.sessionId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (): void => {
          this.matSnackBar.open(
            'Session deleted !',
            'Close',
            { duration: 3000 }
          );

          this.navigateToSessions();
        },
        error: (): void => {
          this.showError('Unable to delete the session.');
        }
      });
  }

  public participate(): void {
    if (this.isAdmin || !this.sessionId || !this.userId) {
      return;
    }

    this.sessionApiService
      .participate(this.sessionId, this.userId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (): void => this.fetchSession(),
        error: (): void => {
          this.showError('Unable to participate in the session.');
        }
      });
  }

  public unParticipate(): void {
    if (this.isAdmin || !this.sessionId || !this.userId) {
      return;
    }

    this.sessionApiService
      .unParticipate(this.sessionId, this.userId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (): void => this.fetchSession(),
        error: (): void => {
          this.showError('Unable to cancel participation.');
        }
      });
  }

  private fetchSession(): void {
    this.sessionApiService
      .detail(this.sessionId)
      .pipe(
        tap((session: Session): void => {
          this.session = session;
          this.isParticipate =
            session.users.includes(Number(this.userId));
        }),
        switchMap((session: Session) =>
          this.teacherService.detail(
            session.teacher_id.toString()
          )
        ),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: (teacher: Teacher): void => {
          this.teacher = teacher;
        },
        error: (): void => {
          this.showError('Unable to load session details.');
        }
      });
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
