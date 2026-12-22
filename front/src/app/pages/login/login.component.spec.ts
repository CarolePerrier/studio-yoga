import { expect, jest } from '@jest/globals';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { Router, provideRouter } from '@angular/router';

import { LoginComponent } from './login.component';
import { SessionService } from '../../core/service/session.service';
import { SessionInformation } from '../../core/models/sessionInformation.interface';

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  let httpMock: HttpTestingController;
  let sessionService: SessionService;
  let router: Router;
  let element: HTMLElement;

  const loginRequest = {
    email: 'test@example.com',
    password: 'password123'
  };

  const sessionInformation: SessionInformation = {
    token: 'test-token',
    type: 'Bearer',
    id: 1,
    username: 'test@example.com',
    firstName: 'Test',
    lastName: 'User',
    admin: false
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    sessionService = TestBed.inject(SessionService);
    router = TestBed.inject(Router);
    element = fixture.nativeElement;

    fixture.detectChanges();
  });

  afterEach(() => {
    httpMock.verify();
    jest.restoreAllMocks();
  });

  describe('Unit tests', () => {

    it('should create the component', () => {
      expect(component).toBeTruthy();
    });

    it('should have an invalid empty form', () => {
      expect(component.form.invalid).toBe(true);
    });

    it('should require an email', () => {
      expect(component.form.controls.email.hasError('required'))
        .toBe(true);
    });

    it('should reject an invalid email', () => {
      component.form.controls.email.setValue('invalid-email');

      expect(component.form.controls.email.hasError('email'))
        .toBe(true);
    });

    it('should require a password', () => {
      expect(component.form.controls.password.hasError('required'))
        .toBe(true);
    });

    it('should reject a whitespace-only password', () => {
      component.form.controls.password.setValue('   ');

      expect(component.form.controls.password.hasError('pattern'))
        .toBe(true);
    });

    it('should accept valid credentials', () => {
      component.form.setValue(loginRequest);

      expect(component.form.valid).toBe(true);
    });

    it('should not submit an invalid form', () => {
      component.submit();

      httpMock.expectNone('/api/auth/login');

      expect(sessionService.isLogged).toBe(false);
    });
  });

  describe('Integration tests', () => {

    it('should disable the submit button when the form is invalid', () => {
      const button = element.querySelector<HTMLButtonElement>(
        'button[type="submit"]'
      )!;

      expect(button.disabled).toBe(true);
    });

    it('should enable the submit button when the form is valid', () => {
      component.form.setValue(loginRequest);
      fixture.detectChanges();

      const button = element.querySelector<HTMLButtonElement>(
        'button[type="submit"]'
      )!;

      expect(button.disabled).toBe(false);
    });

    it('should toggle password visibility', () => {
      const passwordInput = element.querySelector<HTMLInputElement>(
        '#login-password'
      )!;

      const toggleButton = element.querySelector<HTMLButtonElement>(
        'button[aria-label="Show password"]'
      )!;

      expect(passwordInput.type).toBe('password');

      toggleButton.click();
      fixture.detectChanges();

      expect(passwordInput.type).toBe('text');
      expect(component.hide).toBe(false);

      toggleButton.click();
      fixture.detectChanges();

      expect(passwordInput.type).toBe('password');
      expect(component.hide).toBe(true);
    });

    it('should authenticate the user and navigate to sessions', () => {
      const navigateSpy = jest.spyOn(router, 'navigate')
        .mockResolvedValue(true);

      component.form.setValue(loginRequest);
      fixture.detectChanges();

      const form = element.querySelector('form')!;

      form.dispatchEvent(new Event('submit', {
        bubbles: true,
        cancelable: true
      }));

      const req = httpMock.expectOne('/api/auth/login');

      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(loginRequest);

      req.flush(sessionInformation);

      expect(sessionService.isLogged).toBe(true);
      expect(sessionService.sessionInformation)
        .toEqual(sessionInformation);

      expect(navigateSpy).toHaveBeenCalledWith(['/sessions']);
      expect(component.onError).toBe(false);
    });

    it('should display an error for invalid credentials', () => {
      component.form.setValue(loginRequest);
      component.submit();

      const req = httpMock.expectOne('/api/auth/login');

      req.flush(
        { message: 'Unauthorized' },
        { status: 401, statusText: 'Unauthorized' }
      );

      fixture.detectChanges();

      expect(component.onError).toBe(true);
      expect(sessionService.isLogged).toBe(false);

      expect(
        element.querySelector('[role="alert"]')?.textContent?.trim()
      ).toBe('An error occurred');
    });

    it('should clear the previous error on a new login attempt', () => {
      jest.spyOn(router, 'navigate').mockResolvedValue(true);

      component.onError = true;
      component.form.setValue(loginRequest);

      component.submit();

      expect(component.onError).toBe(false);

      httpMock.expectOne('/api/auth/login')
        .flush(sessionInformation);
    });

    it('should handle a navigation error after login', async () => {
      const error = new Error('Navigation error');

      jest.spyOn(router, 'navigate')
        .mockRejectedValue(error);

      const consoleSpy = jest.spyOn(console, 'error')
        .mockImplementation(() => {});

      component.form.setValue(loginRequest);
      component.submit();

      httpMock.expectOne('/api/auth/login')
        .flush(sessionInformation);

      await Promise.resolve();

      expect(consoleSpy).toHaveBeenCalledWith(
        'Navigation failed',
        error
      );
    });
  });
});
