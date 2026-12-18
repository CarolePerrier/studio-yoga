import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AsyncPipe } from '@angular/common';
import { Observable } from 'rxjs';

import { SessionService } from './core/service/session.service';
import { MaterialModule } from './shared/material.module';

@Component({
  selector: 'app-root',
  imports: [
    AsyncPipe,
    MaterialModule,
    RouterOutlet,
    RouterLink,
    RouterLinkActive
  ],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent {

  private readonly router = inject(Router);
  private readonly sessionService = inject(SessionService);

  public $isLogged(): Observable<boolean> {
    return this.sessionService.$isLogged();
  }

  public logout(): void {
    this.sessionService.logOut();

    this.router.navigate(['/']).catch((error: unknown) => {
      console.error('Navigation failed', error);
    });
  }
}
