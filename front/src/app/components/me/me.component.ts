import { Component, OnInit, DestroyRef, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe, UpperCasePipe } from '@angular/common';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';

import { User } from '../../core/models/user.interface';
import { SessionService } from '../../core/service/session.service';
import { UserService } from '../../core/service/user.service';
import { MaterialModule } from '../../shared/material.module';

@Component({
  selector: 'app-me',
  imports: [DatePipe, UpperCasePipe, MaterialModule],
  templateUrl: './me.component.html',
  styleUrls: ['./me.component.scss']
})
export class MeComponent implements OnInit {

  private readonly router = inject(Router);
  private readonly sessionService = inject(SessionService);
  private readonly matSnackBar = inject(MatSnackBar);
  private readonly userService = inject(UserService);
  private readonly destroyRef = inject(DestroyRef);

  public user: User | undefined;

  public ngOnInit(): void {
    const session = this.sessionService.sessionInformation;

    if (!session) {
      return;
    }

    this.userService
      .getById(session.id.toString())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((user: User): void => {
        this.user = user;
      });
  }

  public back(): void {
    window.history.back();
  }

  public delete(): void {
    const session = this.sessionService.sessionInformation;

    if (!session) {
      return;
    }

    this.userService
      .delete(session.id.toString())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((): void => {
        this.matSnackBar.open(
          'Your account has been deleted!',
          'Close',
          { duration: 3000 }
        );

        this.sessionService.logOut();

        this.router.navigate(['/']).catch((error: unknown) => {
          console.error('Navigation failed', error);
        });
      });
  }
}
