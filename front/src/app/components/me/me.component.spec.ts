import { expect, jest } from '@jest/globals';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import {
  MatSnackBar,
  MatSnackBarRef,
  TextOnlySnackBar
} from '@angular/material/snack-bar';
import { Router, provideRouter } from '@angular/router';

import { MeComponent } from './me.component';
import { SessionService } from '../../core/service/session.service';
import { SessionInformation } from '../../core/models/sessionInformation.interface';
import { User } from '../../core/models/user.interface';

describe('MeComponent', () => {
  let component: MeComponent;
  let fixture: ComponentFixture<MeComponent>;
  let httpMock: HttpTestingController;
  let sessionService: SessionService;
  let router: Router;
  let element: HTMLElement;

  const sessionInformation: SessionInformation = {
    token: 'test-token',
    type: 'Bearer',
    id: 1,
    username: 'test@example.com',
    firstName: 'Alice',
    lastName: 'Martin',
    admin: false
  };

  const user: User = {
    id: 1,
    email: 'test@example.com',
    firstName: 'Alice',
    lastName: 'Martin',
    admin: false,
    createdAt: new Date('2026-01-01'),
    updatedAt: new Date('2026-02-01')
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MeComponent],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    sessionService = TestBed.inject(SessionService);
    httpMock = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);

    fixture = TestBed.createComponent(MeComponent);
    component = fixture.componentInstance;
    element = fixture.nativeElement;
    jest.spyOn(
      fixture.debugElement.injector.get(MatSnackBar),
      'open'
    ).mockReturnValue({} as MatSnackBarRef<TextOnlySnackBar>);
  });

  afterEach(() => {
    httpMock.verify();
    jest.restoreAllMocks();
  });

  function initializeAccount(account: User = user): void {
    sessionService.logIn({
      ...sessionInformation,
      admin: account.admin
    });

    fixture.detectChanges();

    const req = httpMock.expectOne('api/user/1');

    expect(req.request.method).toBe('GET');

    req.flush(account);
    fixture.detectChanges();
  }

  describe('Unit tests', () => {

    it('should create the component', () => {
      expect(component).toBeTruthy();
    });

    it('should not retrieve a user without a session', () => {
      fixture.detectChanges();

      httpMock.expectNone('api/user/1');

      expect(component.user).toBeUndefined();
    });

    it('should not delete a user without a session', () => {
      component.delete();

      httpMock.expectNone('api/user/1');
    });

    it('should navigate back in browser history', () => {
      const backSpy = jest.spyOn(window.history, 'back')
        .mockImplementation(() => { });

      component.back();

      expect(backSpy).toHaveBeenCalledTimes(1);
    });
  });

  describe('Integration tests', () => {

    it('should retrieve the authenticated user information', () => {
      initializeAccount();

      expect(component.user).toEqual(user);
    });

    it('should display the user information', () => {
      initializeAccount();

      expect(element.textContent).toContain('Alice MARTIN');
      expect(element.textContent).toContain('test@example.com');
      expect(element.textContent).toContain('Created at:');
      expect(element.textContent).toContain('Last update:');
    });

    it('should display the delete button for a regular user', () => {
      initializeAccount();

      expect(
        element.querySelector('.account-delete button')
      ).not.toBeNull();

      expect(element.textContent).not.toContain('You are admin');
    });

    it('should display admin information without a delete button', () => {
      initializeAccount({
        ...user,
        admin: true
      });

      expect(element.textContent).toContain('You are admin');

      expect(
        element.querySelector('.account-delete button')
      ).toBeNull();
    });

    it('should navigate back when the back button is clicked', () => {
      const backSpy = jest.spyOn(window.history, 'back')
        .mockImplementation(() => { });

      fixture.detectChanges();

      const button = element.querySelector<HTMLButtonElement>(
        'button[aria-label="Go back"]'
      )!;

      button.click();

      expect(backSpy).toHaveBeenCalledTimes(1);
    });

    it('should delete the account and log out', () => {
      initializeAccount();

      const navigateSpy = jest.spyOn(router, 'navigate')
        .mockResolvedValue(true);

      const snackBarSpy = jest.spyOn(
        fixture.debugElement.injector.get(MatSnackBar),
        'open'
      );

      const button = element.querySelector<HTMLButtonElement>(
        '.account-delete button'
      )!;

      button.click();

      const req = httpMock.expectOne('api/user/1');

      expect(req.request.method).toBe('DELETE');

      req.flush(null);

      expect(sessionService.isLogged).toBe(false);
      expect(sessionService.sessionInformation).toBeUndefined();

      expect(snackBarSpy).toHaveBeenCalledWith(
        'Your account has been deleted!',
        'Close',
        { duration: 3000 }
      );

      expect(navigateSpy).toHaveBeenCalledWith(['/']);
    });

    it('should handle a navigation error after account deletion', async () => {
      initializeAccount();

      const error = new Error('Navigation error');

      jest.spyOn(router, 'navigate')
        .mockRejectedValue(error);

      const consoleSpy = jest.spyOn(console, 'error')
        .mockImplementation(() => { });

      component.delete();

      httpMock.expectOne('api/user/1').flush(null);

      await Promise.resolve();

      expect(consoleSpy).toHaveBeenCalledWith(
        'Navigation failed',
        error
      );
    });
  });
});
