import { expect } from '@jest/globals';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { AuthGuard } from './auth.guard';
import { SessionService } from '../core/service/session.service';

describe('AuthGuard', () => {
  let guard: AuthGuard;
  let router: Router;
  let sessionService: SessionService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([])]
    });

    guard = TestBed.inject(AuthGuard);
    router = TestBed.inject(Router);
    sessionService = TestBed.inject(SessionService);
  });

  it('should be created', () => {
    expect(guard).toBeTruthy();
  });

  it('should allow access when the user is logged in', () => {
    sessionService.isLogged = true;

    expect(guard.canActivate()).toBe(true);
  });

  it('should redirect to login when the user is not logged in', () => {
    sessionService.isLogged = false;

    expect(guard.canActivate()).toEqual(
      router.createUrlTree(['/login'])
    );
  });
});
