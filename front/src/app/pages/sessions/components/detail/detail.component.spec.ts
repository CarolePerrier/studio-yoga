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
import {
  ActivatedRoute,
  Router,
  convertToParamMap,
  provideRouter
} from '@angular/router';

import { DetailComponent } from './detail.component';
import { SessionService } from '../../../../core/service/session.service';
import { SessionInformation } from '../../../../core/models/sessionInformation.interface';
import { Session } from '../../../../core/models/session.interface';
import { Teacher } from '../../../../core/models/teacher.interface';

describe('DetailComponent', () => {

  let component: DetailComponent;
  let fixture: ComponentFixture<DetailComponent>;
  let httpMock: HttpTestingController;
  let sessionService: SessionService;
  let router: Router;
  let snackBar: MatSnackBar;
  let element: HTMLElement;

  const routeMock = {
    snapshot: {
      paramMap: convertToParamMap({ id: '1' })
    }
  };

  const sessionInformation: SessionInformation = {
    token: 'test-token',
    type: 'Bearer',
    id: 1,
    username: 'test@example.com',
    firstName: 'Alice',
    lastName: 'Martin',
    admin: false
  };

  const session: Session = {
    id: 1,
    name: 'Morning Yoga',
    description: 'Relaxing morning session',
    date: '2026-06-15',
    teacher_id: 2,
    users: [],
    createdAt: '2026-01-01',
    updatedAt: '2026-02-01'
  };

  const teacher: Teacher = {
    id: 2,
    firstName: 'Sophie',
    lastName: 'Martin',
    createdAt: new Date('2026-01-01'),
    updatedAt: new Date('2026-02-01')
  };

  beforeEach(async () => {

    routeMock.snapshot.paramMap =
      convertToParamMap({ id: '1' });

    await TestBed.configureTestingModule({
      imports: [DetailComponent],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: routeMock
        }
      ]
    }).compileComponents();

    sessionService = TestBed.inject(SessionService);
    httpMock = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);

    jest.spyOn(router, 'navigate')
      .mockResolvedValue(true);

    fixture = TestBed.createComponent(DetailComponent);
    component = fixture.componentInstance;
    element = fixture.nativeElement;

    snackBar = fixture.debugElement.injector.get(MatSnackBar);

    jest.spyOn(snackBar, 'open')
      .mockReturnValue({} as MatSnackBarRef<TextOnlySnackBar>);
  });

  afterEach(() => {
    httpMock.verify();
    jest.restoreAllMocks();
  });

  function flushSessionDetails(
    currentSession: Session = session
  ): void {

    const sessionRequest = httpMock.expectOne('api/session/1');

    expect(sessionRequest.request.method).toBe('GET');

    sessionRequest.flush(currentSession);

    const teacherRequest = httpMock.expectOne('/api/teacher/2');

    expect(teacherRequest.request.method).toBe('GET');

    teacherRequest.flush(teacher);

    fixture.detectChanges();
  }

  function initializeDetail(
    admin = false,
    currentSession: Session = session
  ): void {

    sessionService.logIn({
      ...sessionInformation,
      admin
    });

    fixture.detectChanges();

    flushSessionDetails(currentSession);
  }

  function findButton(
    label: string
  ): HTMLButtonElement | undefined {

    return Array.from(
      element.querySelectorAll<HTMLButtonElement>('button')
    ).find(button =>
      button.querySelector('span.ml1')?.textContent?.trim() === label
    );
  }

  describe('Unit tests', () => {

    it('should create the component', () => {
      expect(component).toBeTruthy();
    });

    it('should redirect when the session id is missing', () => {

      routeMock.snapshot.paramMap = convertToParamMap({});

      sessionService.logIn(sessionInformation);

      fixture.detectChanges();

      expect(router.navigate).toHaveBeenCalledWith(['/sessions']);

      httpMock.expectNone('api/session/1');
    });

    it('should redirect when the user is not authenticated', () => {

      fixture.detectChanges();

      expect(router.navigate).toHaveBeenCalledWith(['/sessions']);

      httpMock.expectNone('api/session/1');
    });

    it('should navigate back in browser history', () => {

      const backSpy = jest.spyOn(window.history, 'back')
        .mockImplementation(() => { });

      component.back();

      expect(backSpy).toHaveBeenCalledTimes(1);
    });

    it('should prevent a regular user from deleting a session', () => {

      initializeDetail(false);

      component.delete();

      httpMock.expectNone('api/session/1');
    });

    it('should not delete a session without a session id', () => {

      component.isAdmin = true;
      component.sessionId = '';

      component.delete();

      httpMock.expectNone('api/session/');
    });

    it('should prevent an admin from participating', () => {

      initializeDetail(true);

      component.participate();

      httpMock.expectNone('api/session/1/participate/1');
    });

    it('should prevent an admin from cancelling participation', () => {

      initializeDetail(true);

      component.unParticipate();

      httpMock.expectNone('api/session/1/participate/1');
    });

    it('should not participate without a session id', () => {

      component.userId = '1';
      component.sessionId = '';

      component.participate();

      httpMock.expectNone('api/session//participate/1');
    });

    it('should not participate without a user id', () => {

      component.sessionId = '1';
      component.userId = '';

      component.participate();

      httpMock.expectNone('api/session/1/participate/');
    });

    it('should not cancel participation without a session id', () => {

      component.userId = '1';
      component.sessionId = '';

      component.unParticipate();

      httpMock.expectNone('api/session//participate/1');
    });

    it('should not cancel participation without a user id', () => {

      component.sessionId = '1';
      component.userId = '';

      component.unParticipate();

      httpMock.expectNone('api/session/1/participate/');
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

    it('should retrieve the session and teacher information', () => {

      initializeDetail();

      expect(component.session).toEqual(session);
      expect(component.teacher).toEqual(teacher);
      expect(component.sessionId).toBe('1');
      expect(component.userId).toBe('1');
      expect(component.isAdmin).toBe(false);
      expect(component.isParticipate).toBe(false);
    });

    it('should display the session information', () => {

      initializeDetail();

      expect(element.textContent).toContain('Morning Yoga');
      expect(element.textContent).toContain('Relaxing morning session');
      expect(element.textContent).toContain('Sophie');
      expect(element.textContent).toContain('MARTIN');
      expect(element.textContent).toContain('0 attendees');
      expect(element.textContent).toContain('Created at:');
      expect(element.textContent).toContain('Last update:');
    });

    it('should navigate back when the back button is clicked', () => {

      initializeDetail();

      const backSpy = jest.spyOn(window.history, 'back')
        .mockImplementation(() => { });

      element.querySelector<HTMLButtonElement>(
        'button[aria-label="Go back"]'
      )!.click();

      expect(backSpy).toHaveBeenCalledTimes(1);
    });

    it('should display the delete button for an admin', () => {

      initializeDetail(true);

      expect(component.isAdmin).toBe(true);
      expect(findButton('Delete')).toBeDefined();
      expect(findButton('Participate')).toBeUndefined();
      expect(findButton('Do not participate')).toBeUndefined();
    });

    it('should display the participate button for a regular user', () => {

      initializeDetail(false);

      expect(findButton('Participate')).toBeDefined();
      expect(findButton('Delete')).toBeUndefined();
      expect(findButton('Do not participate')).toBeUndefined();
    });

    it('should display the cancellation button for a participant', () => {

      initializeDetail(false, {
        ...session,
        users: [1]
      });

      expect(component.isParticipate).toBe(true);
      expect(findButton('Do not participate')).toBeDefined();
      expect(findButton('Participate')).toBeUndefined();
      expect(element.textContent).toContain('1 attendees');
    });

    it('should delete a session and redirect to the session list', () => {

      initializeDetail(true);

      findButton('Delete')!.click();

      const req = httpMock.expectOne('api/session/1');

      expect(req.request.method).toBe('DELETE');

      req.flush(null);

      expect(snackBar.open).toHaveBeenCalledWith(
        'Session deleted !',
        'Close',
        { duration: 3000 }
      );

      expect(router.navigate).toHaveBeenCalledWith(['/sessions']);
    });

    it('should handle a session deletion error', () => {

      initializeDetail(true);

      component.delete();

      const req = httpMock.expectOne('api/session/1');

      req.flush(null, {
        status: 403,
        statusText: 'Forbidden'
      });

      expect(snackBar.open).toHaveBeenCalledWith(
        'Unable to delete the session.',
        'Close',
        { duration: 3000 }
      );

      expect(router.navigate).not.toHaveBeenCalled();
    });

    it('should participate in a session and refresh its details', () => {

      initializeDetail();

      findButton('Participate')!.click();

      const req = httpMock.expectOne(
        'api/session/1/participate/1'
      );

      expect(req.request.method).toBe('POST');
      expect(req.request.body).toBeNull();

      req.flush(null);

      flushSessionDetails({
        ...session,
        users: [1]
      });

      expect(component.isParticipate).toBe(true);
      expect(findButton('Do not participate')).toBeDefined();
      expect(element.textContent).toContain('1 attendees');
    });

    it('should handle a participation error', () => {

      initializeDetail();

      component.participate();

      const req = httpMock.expectOne(
        'api/session/1/participate/1'
      );

      req.flush(null, {
        status: 400,
        statusText: 'Bad Request'
      });

      expect(snackBar.open).toHaveBeenCalledWith(
        'Unable to participate in the session.',
        'Close',
        { duration: 3000 }
      );

      expect(component.isParticipate).toBe(false);
    });

    it('should cancel participation and refresh the session details', () => {

      initializeDetail(false, {
        ...session,
        users: [1]
      });

      findButton('Do not participate')!.click();

      const req = httpMock.expectOne(
        'api/session/1/participate/1'
      );

      expect(req.request.method).toBe('DELETE');

      req.flush(null);

      flushSessionDetails(session);

      expect(component.isParticipate).toBe(false);
      expect(findButton('Participate')).toBeDefined();
      expect(element.textContent).toContain('0 attendees');
    });

    it('should handle a participation cancellation error', () => {

      initializeDetail(false, {
        ...session,
        users: [1]
      });

      component.unParticipate();

      const req = httpMock.expectOne(
        'api/session/1/participate/1'
      );

      req.flush(null, {
        status: 400,
        statusText: 'Bad Request'
      });

      expect(snackBar.open).toHaveBeenCalledWith(
        'Unable to cancel participation.',
        'Close',
        { duration: 3000 }
      );

      expect(component.isParticipate).toBe(true);
    });

    it('should handle a session retrieval error', () => {

      sessionService.logIn(sessionInformation);

      fixture.detectChanges();

      httpMock.expectOne('api/session/1').flush(null, {
        status: 404,
        statusText: 'Not Found'
      });

      expect(component.session).toBeUndefined();

      httpMock.expectNone('/api/teacher/2');

      expect(snackBar.open).toHaveBeenCalledWith(
        'Unable to load session details.',
        'Close',
        { duration: 3000 }
      );
    });

    it('should handle a teacher retrieval error', () => {

      sessionService.logIn(sessionInformation);

      fixture.detectChanges();

      httpMock.expectOne('api/session/1').flush(session);

      httpMock.expectOne('/api/teacher/2').flush(null, {
        status: 404,
        statusText: 'Not Found'
      });

      expect(component.session).toEqual(session);
      expect(component.teacher).toBeUndefined();

      expect(snackBar.open).toHaveBeenCalledWith(
        'Unable to load session details.',
        'Close',
        { duration: 3000 }
      );
    });
  });
});
