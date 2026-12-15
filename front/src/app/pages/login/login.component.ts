import { Component, DestroyRef, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { SessionInformation } from '../../core/models/sessionInformation.interface';
import { SessionService } from '../../core/service/session.service';
import { LoginRequest } from '../../core/models/loginRequest.interface';
import { AuthService } from '../../core/service/auth.service';
import { MaterialModule } from '../../shared/material.module';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-login',
  imports: [CommonModule, MaterialModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {

  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly sessionService = inject(SessionService);
  private readonly destroyRef = inject(DestroyRef);

  public hide = true;
  public onError = false;

  public readonly form = this.fb.nonNullable.group({
  email: [
    '',
    [
      Validators.required,
      Validators.email
    ]
  ],
  password: [
    '',
    [
      Validators.required,
      Validators.pattern(/\S/)
    ]
  ]
});

  public submit(): void {
    if (this.form.invalid) {
      return;
    }

    this.onError = false;

    const loginRequest: LoginRequest = this.form.getRawValue();

    this.authService
      .login(loginRequest)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (response: SessionInformation): void => {
          this.sessionService.logIn(response);

          this.router.navigate(['/sessions']).catch((error: unknown) => {
            console.error('Navigation failed', error);
          });
        },
        error: (): void => {
          this.onError = true;
        }
      });
  }
}
