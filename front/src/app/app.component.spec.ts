import { expect, jest } from '@jest/globals';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { AppComponent } from './app.component';
import { SessionService } from './core/service/session.service';
import { SessionInformation } from './core/models/sessionInformation.interface';

describe('AppComponent', () => {
  let component: AppComponent;
  let fixture: ComponentFixture<AppComponent>;
  let sessionService: SessionService;
  let router: Router;
  let element: HTMLElement;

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
      imports: [AppComponent],
      providers: [provideRouter([])]
    }).compileComponents();

    fixture = TestBed.createComponent(AppComponent);
    component = fixture.componentInstance;
    sessionService = TestBed.inject(SessionService);
    router = TestBed.inject(Router);
    element = fixture.nativeElement;

    fixture.detectChanges();
  });

  afterEach(() => {
    jest.restoreAllMocks();
  });

  describe('Unit tests', () => {

    it('should create the application', () => {
      expect(component).toBeTruthy();
    });

    it('should expose the authentication state', () => {
      const states: boolean[] = [];

      const subscription = component.$isLogged()
        .subscribe(state => states.push(state));

      sessionService.logIn(sessionInformation);
      sessionService.logOut();

      expect(states).toEqual([false, true, false]);

      subscription.unsubscribe();
    });

    it('should log out and navigate to the home page', () => {
      const navigateSpy = jest.spyOn(router, 'navigate')
        .mockResolvedValue(true);

      sessionService.logIn(sessionInformation);

      component.logout();

      expect(sessionService.isLogged).toBe(false);
      expect(sessionService.sessionInformation).toBeUndefined();
      expect(navigateSpy).toHaveBeenCalledWith(['/']);
    });

    it('should handle a logout navigation error', async () => {
      const error = new Error('Navigation error');

      jest.spyOn(router, 'navigate')
        .mockRejectedValue(error);

      const consoleSpy = jest.spyOn(console, 'error')
        .mockImplementation(() => {});

      component.logout();

      await Promise.resolve();

      expect(consoleSpy).toHaveBeenCalledWith(
        'Navigation failed',
        error
      );
    });
  });

  describe('Integration tests', () => {

    it('should display the application title', () => {
      expect(
        element.querySelector('.app-title')?.textContent?.trim()
      ).toBe('Yoga app');
    });

    it('should display login and register links when logged out', () => {
      expect(element.querySelector('a[href="/login"]'))
        .not.toBeNull();

      expect(element.querySelector('a[href="/register"]'))
        .not.toBeNull();

      expect(element.querySelector('a[href="/sessions"]'))
        .toBeNull();

      expect(element.querySelector('a[href="/me"]'))
        .toBeNull();
    });

    it('should display authenticated navigation when logged in', () => {
      sessionService.logIn(sessionInformation);
      fixture.detectChanges();

      expect(element.querySelector('a[href="/sessions"]'))
        .not.toBeNull();

      expect(element.querySelector('a[href="/me"]'))
        .not.toBeNull();

      expect(element.querySelector('a[href="/login"]'))
        .toBeNull();

      expect(element.querySelector('a[href="/register"]'))
        .toBeNull();

      expect(element.querySelector('nav button')?.textContent?.trim())
        .toBe('Logout');
    });

    it('should log out when the logout button is clicked', () => {
      const navigateSpy = jest.spyOn(router, 'navigate')
        .mockResolvedValue(true);

      sessionService.logIn(sessionInformation);
      fixture.detectChanges();

      const button = element.querySelector<HTMLButtonElement>(
        'nav button'
      )!;

      button.click();
      fixture.detectChanges();

      expect(sessionService.isLogged).toBe(false);
      expect(navigateSpy).toHaveBeenCalledWith(['/']);

      expect(element.querySelector('a[href="/login"]'))
        .not.toBeNull();

      expect(element.querySelector('nav button'))
        .toBeNull();
    });
  });
});
