import { Injectable } from '@angular/core';
import { CanActivate, Router, UrlTree } from '@angular/router';
import { SessionService } from '../core/service/session.service';

@Injectable({
  providedIn: 'root'
})
export class UnauthGuard implements CanActivate {

  constructor(
    private readonly router: Router,
    private readonly sessionService: SessionService
  ) { }

  public canActivate(): boolean | UrlTree {
    if (this.sessionService.isLogged) {
      return this.router.createUrlTree(['/sessions']);
    }

    return true;
  }
}
