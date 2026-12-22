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
  SimpleSnackBar
} from '@angular/material/snack-bar';
import {
  ActivatedRoute,
  Router,
  convertToParamMap,
  provideRouter
} from '@angular/router';

import { FormComponent } from './form.component';
import { SessionService } from '../../../../core/service/session.service';
import { SessionInformation } from '../../../../core/models/sessionInformation.interface';
import { Session } from '../../../../core/models/session.interface';
import { SessionRequest } from '../../../../core/models/sessionRequest.interface';
import { Teacher } from '../../../../core/models/teacher.interface';

describe('FormComponent', () => {

  let component: FormComponent;
  let fixture: ComponentFixture<FormComponent>;
  let httpMock: HttpTestingController;
  let sessionService: SessionService;
  let router: Router;
  let mockRoute: {
    snapshot: {
      paramMap: ReturnType<typeof convertToParamMap>;
    };
  };
  let element: HTMLElement;

  const admin: SessionInformation = {
    token: 'test-token',
    type: 'Bearer',
    id: 1,
    username: 'admin@example.com',
    firstName: 'Alice',
    lastName: 'Martin',
    admin: true
  };

  const teacher: Teacher = {
    id: 1,
    firstName: 'Sophie',
    lastName: 'Martin',
    createdAt: new Date('2026-01-01'),
    updatedAt: new Date('2026-01-01')
  };

  const sessionRequest: SessionRequest = {
    name: 'Morning Yoga',
    date: '2026-12-28',
    teacher_id: 1,
    description: 'Relaxing yoga session'
  };

  const session: Session = {
    ...sessionRequest,
    id: 1,
    date: '2026-12-28T00:00:00',
    users: [2],
    createdAt: '2026-12-01',
    updatedAt: '2026-12-02'
  };

  beforeEach(async () => {

    mockRoute = {
      snapshot: {
        paramMap: convertToParamMap({})
      }
    };

    await TestBed.configureTestingModule({
      imports: [FormComponent],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: mockRoute
        },
        {
          provide: MatSnackBar,
          useValue: {
            open: jest.fn()
          }
        }
      ]
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    sessionService = TestBed.inject(SessionService);
    router = TestBed.inject(Router);

    fixture = TestBed.createComponent(FormComponent);
    component = fixture.componentInstance;
    element = fixture.nativeElement;

    jest.spyOn(router, 'navigate')
      .mockResolvedValue(true);

    spyOnSnackBar();
  });

  afterEach(() => {
    httpMock.verify();
    jest.restoreAllMocks();
  });

  function initializeCreation(): void {

    sessionService.logIn(admin);

    fixture.detectChanges();

    const req = httpMock.expectOne('/api/teacher');

    expect(req.request.method).toBe('GET');

    req.flush([teacher]);

    fixture.detectChanges();
  }

  function initializeUpdate(): void {

    sessionService.logIn(admin);

    mockRoute.snapshot.paramMap = convertToParamMap({
      id: '1'
    });

    fixture.detectChanges();

    const req = httpMock.expectOne('api/session/1');

    expect(req.request.method).toBe('GET');

    req.flush(session);

    fixture.detectChanges();

    httpMock.expectOne('/api/teacher').flush([teacher]);

    fixture.detectChanges();
  }

  function fillValidForm(): void {
    component.sessionForm!.setValue(sessionRequest);
    fixture.detectChanges();
  }

  function getSaveButton(): HTMLButtonElement {
    return element.querySelector<HTMLButtonElement>(
      'button[type="submit"]'
    )!;
  }

  function spyOnSnackBar() {
    return jest.spyOn(
      fixture.debugElement.injector.get(MatSnackBar),
      'open'
    ).mockReturnValue(
      {} as MatSnackBarRef<SimpleSnackBar>
    );
  }

  describe('Unit tests', () => {

    it('should create the component', () => {
      expect(component).toBeTruthy();
    });

    it('should redirect an unauthenticated user', () => {

      fixture.detectChanges();

      expect(router.navigate)
        .toHaveBeenCalledWith(['/sessions']);

      expect(component.sessionForm).toBeUndefined();

      httpMock.expectNone('/api/teacher');
    });

    it('should redirect a regular user', () => {

      sessionService.logIn({
        ...admin,
        admin: false
      });

      fixture.detectChanges();

      expect(router.navigate)
        .toHaveBeenCalledWith(['/sessions']);

      expect(component.sessionForm).toBeUndefined();
    });

    it('should initialize an empty creation form', () => {

      initializeCreation();

      expect(component.onUpdate).toBe(false);

      expect(component.sessionForm!.getRawValue())
        .toEqual({
          name: '',
          date: '',
          teacher_id: null,
          description: ''
        });
    });

    it('should require all mandatory fields', () => {

      initializeCreation();

      const controls = component.sessionForm!.controls;

      expect(controls.name.hasError('required')).toBe(true);
      expect(controls.date.hasError('required')).toBe(true);
      expect(controls.teacher_id.hasError('required')).toBe(true);
      expect(controls.description.hasError('required')).toBe(true);

      expect(component.sessionForm!.invalid).toBe(true);
    });

    it('should reject a name longer than 50 characters', () => {

      initializeCreation();

      const control = component.sessionForm!.controls.name;

      control.setValue('a'.repeat(51));

      expect(control.hasError('maxlength')).toBe(true);
    });

    it('should reject a name containing only spaces', () => {

      initializeCreation();

      const control = component.sessionForm!.controls.name;

      control.setValue('   ');

      expect(control.hasError('pattern')).toBe(true);
    });

    it('should reject a description longer than 2500 characters', () => {

      initializeCreation();

      const control =
        component.sessionForm!.controls.description;

      control.setValue('a'.repeat(2501));

      expect(control.hasError('maxlength')).toBe(true);
    });

    it('should reject a description containing only spaces', () => {

      initializeCreation();

      const control =
        component.sessionForm!.controls.description;

      control.setValue('   ');

      expect(control.hasError('pattern')).toBe(true);
    });

    it('should reject an invalid teacher id', () => {

      initializeCreation();

      const control =
        component.sessionForm!.controls.teacher_id;

      control.setValue(0);

      expect(control.hasError('min')).toBe(true);
    });

    it('should accept valid session information', () => {

      initializeCreation();
      fillValidForm();

      expect(component.sessionForm!.valid).toBe(true);
    });

    it('should not submit without an initialized form', () => {

      component.submit();

      httpMock.expectNone('api/session');
    });

    it('should not submit an invalid form', () => {

      initializeCreation();

      component.submit();

      httpMock.expectNone('api/session');
    });

    it('should prevent submission after logout', () => {

      initializeCreation();
      fillValidForm();

      sessionService.logOut();

      component.submit();

      httpMock.expectNone('api/session');
    });

    it('should prevent submission without admin rights', () => {

      initializeCreation();
      fillValidForm();

      sessionService.logIn({
        ...admin,
        admin: false
      });

      component.submit();

      httpMock.expectNone('api/session');
    });

    it('should prevent duplicate submissions', () => {

      initializeCreation();
      fillValidForm();

      component.submit();

      const req = httpMock.expectOne('api/session');

      expect(component.isSubmitting).toBe(true);

      component.submit();

      httpMock.expectNone('api/session');

      req.flush(session);

      expect(component.isSubmitting).toBe(false);
    });

    it('should reject a null teacher even without validators', () => {

      initializeCreation();
      fillValidForm();

      const control =
        component.sessionForm!.controls.teacher_id;

      control.clearValidators();
      control.setValue(null);
      control.updateValueAndValidity();

      expect(component.sessionForm!.valid).toBe(true);

      component.submit();

      httpMock.expectNone('api/session');
    });

    it('should handle a navigation error', async () => {

      const error = new Error('Navigation error');

      jest.spyOn(router, 'navigate')
        .mockRejectedValue(error);

      const consoleSpy = jest.spyOn(console, 'error')
        .mockImplementation(() => { });

      fixture.detectChanges();

      await Promise.resolve();

      expect(consoleSpy).toHaveBeenCalledWith(
        'Navigation failed',
        error
      );
    });
  });

  describe('Integration tests', () => {

    it('should display the creation form', () => {

      initializeCreation();

      expect(element.querySelector('h1')?.textContent?.trim())
        .toBe('Create session');

      expect(element.querySelector('#session-name'))
        .not.toBeNull();

      expect(element.querySelector('#session-date'))
        .not.toBeNull();

      expect(element.querySelector('mat-select'))
        .not.toBeNull();

      expect(element.querySelector('#session-description'))
        .not.toBeNull();
    });

    it('should disable the save button when the form is invalid', () => {

      initializeCreation();

      expect(getSaveButton().disabled).toBe(true);
    });

    it('should enable the save button when the form is valid', () => {

      initializeCreation();
      fillValidForm();

      expect(getSaveButton().disabled).toBe(false);
    });

    it('should display the required name error', () => {

      initializeCreation();

      component.sessionForm!.controls.name.markAsTouched();

      fixture.detectChanges();

      expect(element.textContent)
        .toContain('Name is required.');
    });

    it('should display the required date error', () => {

      initializeCreation();

      component.sessionForm!.controls.date.markAsTouched();

      fixture.detectChanges();

      expect(element.textContent)
        .toContain('Date is required.');
    });

    it('should display the required teacher error', () => {

      initializeCreation();

      component.sessionForm!.controls.teacher_id.markAsTouched();

      fixture.detectChanges();

      expect(element.textContent)
        .toContain('Teacher is required.');
    });

    it('should display the required description error', () => {

      initializeCreation();

      component.sessionForm!.controls.description.markAsTouched();

      fixture.detectChanges();

      expect(element.textContent)
        .toContain('Description is required.');
    });

    it('should create a session and redirect to the session list', () => {

      initializeCreation();
      fillValidForm();

      const snackBarSpy = spyOnSnackBar();

      getSaveButton().click();

      const req = httpMock.expectOne('api/session');

      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(sessionRequest);

      fixture.detectChanges();

      expect(component.isSubmitting).toBe(true);
      expect(getSaveButton().disabled).toBe(true);
      expect(getSaveButton().textContent).toContain('Saving...');

      req.flush(session);

      expect(component.isSubmitting).toBe(false);

      expect(snackBarSpy).toHaveBeenCalledWith(
        'Session created !',
        'Close',
        { duration: 3000 }
      );

      expect(router.navigate)
        .toHaveBeenCalledWith(['/sessions']);
    });

    it('should handle a session creation error', () => {

      initializeCreation();
      fillValidForm();

      const snackBarSpy = spyOnSnackBar();

      component.submit();

      const req = httpMock.expectOne('api/session');

      req.flush(null, {
        status: 400,
        statusText: 'Bad Request'
      });

      expect(component.isSubmitting).toBe(false);

      expect(snackBarSpy).toHaveBeenCalledWith(
        'Unable to save the session.',
        'Close',
        { duration: 3000 }
      );

      expect(router.navigate).not.toHaveBeenCalled();
    });

    it('should initialize the update form with existing data', () => {

      initializeUpdate();

      expect(component.onUpdate).toBe(true);

      expect(component.sessionForm!.getRawValue())
        .toEqual(sessionRequest);

      expect(element.querySelector('h1')?.textContent?.trim())
        .toBe('Update session');
    });

    it('should update an existing session', () => {

      initializeUpdate();

      const snackBarSpy = spyOnSnackBar();

      component.sessionForm!.controls.name
        .setValue('Updated Yoga');

      fixture.detectChanges();

      getSaveButton().click();

      const req = httpMock.expectOne('api/session/1');

      expect(req.request.method).toBe('PUT');

      expect(req.request.body).toEqual({
        ...sessionRequest,
        name: 'Updated Yoga'
      });

      req.flush({
        ...session,
        name: 'Updated Yoga'
      });

      expect(component.isSubmitting).toBe(false);

      expect(snackBarSpy).toHaveBeenCalledWith(
        'Session updated !',
        'Close',
        { duration: 3000 }
      );

      expect(router.navigate)
        .toHaveBeenCalledWith(['/sessions']);
    });

    it('should handle a session update error', () => {

      initializeUpdate();

      const snackBarSpy = spyOnSnackBar();

      component.submit();

      const req = httpMock.expectOne('api/session/1');

      req.flush(null, {
        status: 404,
        statusText: 'Not Found'
      });

      expect(component.isSubmitting).toBe(false);

      expect(snackBarSpy).toHaveBeenCalledWith(
        'Unable to save the session.',
        'Close',
        { duration: 3000 }
      );

      expect(router.navigate).not.toHaveBeenCalled();
    });

    it('should handle a session retrieval error', () => {

      sessionService.logIn(admin);

      mockRoute.snapshot.paramMap = convertToParamMap({
        id: '1'
      });

      const snackBarSpy = spyOnSnackBar();

      fixture.detectChanges();

      const req = httpMock.expectOne('api/session/1');

      req.flush(null, {
        status: 404,
        statusText: 'Not Found'
      });

      expect(component.sessionForm).toBeUndefined();

      expect(snackBarSpy).toHaveBeenCalledWith(
        'Unable to load the session.',
        'Close',
        { duration: 3000 }
      );

      expect(router.navigate)
        .toHaveBeenCalledWith(['/sessions']);

      httpMock.expectNone('/api/teacher');
    });
  });
});
