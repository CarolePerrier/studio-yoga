import { expect } from '@jest/globals';
import { TestBed } from '@angular/core/testing';
import {
  HttpClient,
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { customJwtInterceptorFn } from './customJwtInterceptorFn';
import { SessionService } from '../core/service/session.service';
import { SessionInformation } from '../core/models/sessionInformation.interface';

describe('customJwtInterceptorFn', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;
  let sessionService: SessionService;

  const sessionInformation: SessionInformation = {
    token: 'test-jwt-token',
    type: 'Bearer',
    id: 1,
    username: 'test@example.com',
    firstName: 'Test',
    lastName: 'User',
    admin: false
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(
          withInterceptors([customJwtInterceptorFn])
        ),
        provideHttpClientTesting()
      ]
    });

    httpClient = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    sessionService = TestBed.inject(SessionService);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should add the JWT authorization header when logged in', () => {
    sessionService.logIn(sessionInformation);

    httpClient.get('/api/session').subscribe();

    const req = httpMock.expectOne('/api/session');

    expect(req.request.headers.get('Authorization'))
      .toBe('Bearer test-jwt-token');

    req.flush([]);
  });

  it('should not add an authorization header when logged out', () => {
    httpClient.get('/api/session').subscribe();

    const req = httpMock.expectOne('/api/session');

    expect(req.request.headers.has('Authorization'))
      .toBe(false);

    req.flush([]);
  });

  it('should stop adding the JWT after logout', () => {
    sessionService.logIn(sessionInformation);
    sessionService.logOut();

    httpClient.get('/api/session').subscribe();

    const req = httpMock.expectOne('/api/session');

    expect(req.request.headers.has('Authorization'))
      .toBe(false);

    req.flush([]);
  });
});
