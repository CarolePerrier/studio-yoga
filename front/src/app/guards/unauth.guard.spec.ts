import { expect } from '@jest/globals';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { UnauthGuard } from './unauth.guard';
import { SessionService } from '../core/service/session.service';

describe('UnauthGuard', () => {
  let guard: UnauthGuard;
  let router: Router;
  let sessionService: SessionService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([])]
    });

    guard = TestBed.inject(UnauthGuard);
    router = TestBed.inject(Router);
    sessionService = TestBed.inject(SessionService);
  });

  it('should be created', () => {
    expect(guard).toBeTruthy();
  });

  it('should allow access when the user is not logged in', () => {
    sessionService.isLogged = false;

    expect(guard.canActivate()).toBe(true);
  });

  it('should redirect to sessions when the user is logged in', () => {
    sessionService.isLogged = true;

    expect(guard.canActivate()).toEqual(
      router.createUrlTree(['/sessions'])
    );
  });
});
