import { expect } from '@jest/globals';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { ListComponent } from './list.component';
import { SessionService } from '../../../../core/service/session.service';
import { SessionInformation } from '../../../../core/models/sessionInformation.interface';
import { Session } from '../../../../core/models/session.interface';

describe('ListComponent', () => {
  let component: ListComponent;
  let fixture: ComponentFixture<ListComponent>;
  let httpMock: HttpTestingController;
  let sessionService: SessionService;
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

  const sessions: Session[] = [
    {
      id: 1,
      name: 'Morning Yoga',
      description: 'Relaxing morning session',
      date: '2026-12-23',
      teacher_id: 1,
      users: []
    },
    {
      id: 2,
      name: 'Evening Yoga',
      description: 'Relaxing evening session',
      date: '2026-12-24',
      teacher_id: 2,
      users: [1]
    }
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ListComponent],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    sessionService = TestBed.inject(SessionService);
    httpMock = TestBed.inject(HttpTestingController);

    fixture = TestBed.createComponent(ListComponent);
    component = fixture.componentInstance;
    element = fixture.nativeElement;
  });

  afterEach(() => {
    httpMock.verify();
  });

  function initializeList(
    admin = false,
    sessionList: Session[] = sessions
  ): void {
    sessionService.logIn({
      ...sessionInformation,
      admin
    });

    fixture.detectChanges();

    const req = httpMock.expectOne('api/session');

    expect(req.request.method).toBe('GET');

    req.flush(sessionList);
    fixture.detectChanges();
  }

  function findButton(label: string): HTMLButtonElement | undefined {
    return Array.from(
      element.querySelectorAll<HTMLButtonElement>('button')
    ).find(button => button.textContent?.includes(label));
  }

  describe('Unit tests', () => {

    it('should create the component', () => {
      expect(component).toBeTruthy();
    });

    it('should return undefined when no user is authenticated', () => {
      expect(component.user).toBeUndefined();
    });

    it('should return the authenticated user information', () => {
      sessionService.logIn(sessionInformation);

      expect(component.user).toEqual(sessionInformation);
    });
  });

  describe('Integration tests', () => {

    it('should display the sessions page title', () => {
      initializeList();

      expect(element.textContent).toContain('Sessions available');
    });

    it('should retrieve and display all sessions', () => {
      initializeList();

      expect(element.querySelectorAll('.item')).toHaveLength(2);

      expect(element.textContent).toContain('Morning Yoga');
      expect(element.textContent).toContain('Evening Yoga');

      expect(element.textContent)
        .toContain('Relaxing morning session');

      expect(element.textContent)
        .toContain('Relaxing evening session');
    });

    it('should display an empty list message', () => {
      initializeList(false, []);

      expect(element.querySelectorAll('.item')).toHaveLength(0);

      expect(element.textContent)
        .toContain('No sessions available.');
    });

    it('should display the create button for an admin', () => {
      initializeList(true);

      expect(findButton('Create')).toBeDefined();
    });

    it('should hide the create button for a regular user', () => {
      initializeList(false);

      expect(findButton('Create')).toBeUndefined();
    });

    it('should display edit buttons for an admin', () => {
      initializeList(true);

      const editButtons = Array.from(
        element.querySelectorAll('button')
      ).filter(button => button.textContent?.includes('Edit'));

      expect(editButtons).toHaveLength(2);
    });

    it('should hide edit buttons for a regular user', () => {
      initializeList(false);

      expect(findButton('Edit')).toBeUndefined();
    });

    it('should display detail buttons for a regular user', () => {
      initializeList(false);

      const detailButtons = Array.from(
        element.querySelectorAll('button')
      ).filter(button => button.textContent?.includes('Detail'));

      expect(detailButtons).toHaveLength(2);
    });

    it('should display detail buttons for an admin', () => {
      initializeList(true);

      const detailButtons = Array.from(
        element.querySelectorAll('button')
      ).filter(button => button.textContent?.includes('Detail'));

      expect(detailButtons).toHaveLength(2);
    });
  });
});
