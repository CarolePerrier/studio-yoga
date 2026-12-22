import { expect, jest } from '@jest/globals';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { Router, provideRouter } from '@angular/router';

import { RegisterComponent } from './register.component';
import { RegisterRequest } from '../../core/models/registerRequest.interface';

describe('RegisterComponent', () => {
  let component: RegisterComponent;
  let fixture: ComponentFixture<RegisterComponent>;
  let httpMock: HttpTestingController;
  let router: Router;
  let element: HTMLElement;

  const registerRequest: RegisterRequest = {
    email: 'test@example.com',
    firstName: 'Alice',
    lastName: 'Martin',
    password: 'password123'
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RegisterComponent],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(RegisterComponent);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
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

    it('should require all registration fields', () => {
      expect(component.form.controls.email.hasError('required'))
        .toBe(true);

      expect(component.form.controls.firstName.hasError('required'))
        .toBe(true);

      expect(component.form.controls.lastName.hasError('required'))
        .toBe(true);

      expect(component.form.controls.password.hasError('required'))
        .toBe(true);
    });

    it('should reject an invalid email', () => {
      component.form.controls.email.setValue('invalid-email');

      expect(component.form.controls.email.hasError('email'))
        .toBe(true);
    });

    it('should reject an email longer than 50 characters', () => {
      component.form.controls.email.setValue(
        `${'a'.repeat(45)}@example.com`
      );

      expect(component.form.controls.email.hasError('maxlength'))
        .toBe(true);
    });

    it('should reject names shorter than 3 characters', () => {
      component.form.controls.firstName.setValue('Al');
      component.form.controls.lastName.setValue('Ma');

      expect(component.form.controls.firstName.hasError('minlength'))
        .toBe(true);

      expect(component.form.controls.lastName.hasError('minlength'))
        .toBe(true);
    });

    it('should reject names longer than 20 characters', () => {
      component.form.controls.firstName.setValue('a'.repeat(21));
      component.form.controls.lastName.setValue('b'.repeat(21));

      expect(component.form.controls.firstName.hasError('maxlength'))
        .toBe(true);

      expect(component.form.controls.lastName.hasError('maxlength'))
        .toBe(true);
    });

    it('should reject whitespace-only names', () => {
      component.form.controls.firstName.setValue('   ');
      component.form.controls.lastName.setValue('   ');

      expect(component.form.controls.firstName.hasError('pattern'))
        .toBe(true);

      expect(component.form.controls.lastName.hasError('pattern'))
        .toBe(true);
    });

    it('should reject a password shorter than 6 characters', () => {
      component.form.controls.password.setValue('12345');

      expect(component.form.controls.password.hasError('minlength'))
        .toBe(true);
    });

    it('should reject a password longer than 40 characters', () => {
      component.form.controls.password.setValue('a'.repeat(41));

      expect(component.form.controls.password.hasError('maxlength'))
        .toBe(true);
    });

    it('should reject a whitespace-only password', () => {
      component.form.controls.password.setValue('      ');

      expect(component.form.controls.password.hasError('pattern'))
        .toBe(true);
    });

    it('should accept valid registration information', () => {
      component.form.setValue(registerRequest);

      expect(component.form.valid).toBe(true);
    });

    it('should not submit an invalid form', () => {
      component.submit();

      httpMock.expectNone('/api/auth/register');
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
      component.form.setValue(registerRequest);
      fixture.detectChanges();

      const button = element.querySelector<HTMLButtonElement>(
        'button[type="submit"]'
      )!;

      expect(button.disabled).toBe(false);
    });

    it('should register a user and navigate to login', () => {
      const navigateSpy = jest.spyOn(router, 'navigate')
        .mockResolvedValue(true);

      component.form.setValue(registerRequest);
      fixture.detectChanges();

      const form = element.querySelector('form')!;

      form.dispatchEvent(new Event('submit', {
        bubbles: true,
        cancelable: true
      }));

      const req = httpMock.expectOne('/api/auth/register');

      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(registerRequest);

      req.flush({
        message: 'User registered successfully'
      });

      expect(navigateSpy).toHaveBeenCalledWith(['/login']);
      expect(component.onError).toBe(false);
    });

    it('should display an error when the email is already registered', () => {
      component.form.setValue(registerRequest);
      component.submit();

      const req = httpMock.expectOne('/api/auth/register');

      req.flush(
        { message: 'Email already registered' },
        { status: 400, statusText: 'Bad Request' }
      );

      fixture.detectChanges();

      expect(component.onError).toBe(true);

      expect(
        element.querySelector('[role="alert"]')?.textContent?.trim()
      ).toBe('An error occurred');
    });

    it('should clear the previous error on a new registration attempt', () => {
      jest.spyOn(router, 'navigate').mockResolvedValue(true);

      component.onError = true;
      component.form.setValue(registerRequest);

      component.submit();

      expect(component.onError).toBe(false);

      httpMock.expectOne('/api/auth/register').flush({
        message: 'User registered successfully'
      });
    });

    it('should handle a navigation error after registration', async () => {
      const error = new Error('Navigation error');

      jest.spyOn(router, 'navigate')
        .mockRejectedValue(error);

      const consoleSpy = jest.spyOn(console, 'error')
        .mockImplementation(() => {});

      component.form.setValue(registerRequest);
      component.submit();

      httpMock.expectOne('/api/auth/register').flush({
        message: 'User registered successfully'
      });

      await Promise.resolve();

      expect(consoleSpy).toHaveBeenCalledWith(
        'Navigation failed',
        error
      );
    });
  });
});
