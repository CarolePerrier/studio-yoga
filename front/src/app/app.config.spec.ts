import { expect } from '@jest/globals';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { appConfig } from './app.config';
import { SessionService } from './core/service/session.service';
import { SessionInformation } from './core/models/sessionInformation.interface';

describe('Application configuration', () => {

  let router: Router;
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;
  let sessionService: SessionService;

  const sessionInformation: SessionInformation = {
    token: 'test-token',
    type: 'Bearer',
    id: 1,
    username: 'admin@example.com',
    firstName: 'Alice',
    lastName: 'Martin',
    admin: true
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        ...appConfig.providers,
        provideHttpClientTesting()
      ]
    });

    router = TestBed.inject(Router);
    httpClient = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    sessionService = TestBed.inject(SessionService);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should provide the application router', () => {
    expect(router).toBeTruthy();
  });

  it('should register the application routes', () => {
    expect(router.config.map(route => route.path))
      .toEqual([
        '',
        'register',
        'login',
        'sessions',
        'me',
        '404',
        '**'
      ]);
  });

  it('should provide HttpClient', () => {
    expect(httpClient).toBeTruthy();
  });

  it('should register the JWT interceptor for authenticated requests', () => {
    sessionService.logIn(sessionInformation);

    httpClient.get('/api/test').subscribe();

    const req = httpMock.expectOne('/api/test');

    expect(req.request.headers.get('Authorization'))
      .toBe('Bearer test-token');

    req.flush({});
  });

  it('should not add a JWT header to unauthenticated requests', () => {
    httpClient.get('/api/test').subscribe();

    const req = httpMock.expectOne('/api/test');

    expect(req.request.headers.has('Authorization'))
      .toBe(false);

    req.flush({});
  });

});
