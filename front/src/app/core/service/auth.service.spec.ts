import { describe, beforeEach, afterEach, it, expect, jest } from '@jest/globals';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { AuthService } from './auth.service';
import { LoginRequest } from '../models/loginRequest.interface';
import { RegisterRequest } from '../models/registerRequest.interface';
import { SessionInformation } from '../models/sessionInformation.interface';
import { MessageResponse } from '../models/messageResponse.interface';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  const loginRequest: LoginRequest = {
    email: 'user@example.com',
    password: 'password123'
  };

  const registerRequest: RegisterRequest = {
    email: 'user@example.com',
    firstName: 'John',
    lastName: 'Doe',
    password: 'password123'
  };

  const sessionInformation: SessionInformation = {
    token: 'mock-jwt-token',
    type: 'Bearer',
    id: 1,
    username: 'user@example.com',
    firstName: 'John',
    lastName: 'Doe',
    admin: false
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        AuthService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should log in a user', () => {
    service.login(loginRequest).subscribe(response => {
      expect(response).toEqual(sessionInformation);
    });

    const req = httpMock.expectOne('/api/auth/login');

    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(loginRequest);

    req.flush(sessionInformation);
  });

  it('should handle invalid login credentials', () => {
    const errorHandler = jest.fn();

    service.login(loginRequest).subscribe({
      error: errorHandler
    });

    const req = httpMock.expectOne('/api/auth/login');

    req.flush(
      { message: 'Invalid credentials' },
      { status: 401, statusText: 'Unauthorized' }
    );

    expect(errorHandler).toHaveBeenCalledWith(
      expect.objectContaining({ status: 401 })
    );
  });

  it('should register a new user', () => {
    const messageResponse: MessageResponse = {
      message: 'User registered successfully!'
    };

    service.register(registerRequest).subscribe(response => {
      expect(response).toEqual(messageResponse);
    });

    const req = httpMock.expectOne('/api/auth/register');

    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(registerRequest);

    req.flush(messageResponse);
  });

  it('should handle an already registered email', () => {
    const errorHandler = jest.fn();

    service.register(registerRequest).subscribe({
      error: errorHandler
    });

    const req = httpMock.expectOne('/api/auth/register');

    req.flush(
      { message: 'Email is already taken!' },
      { status: 400, statusText: 'Bad Request' }
    );

    expect(errorHandler).toHaveBeenCalledWith(
      expect.objectContaining({ status: 400 })
    );
  });
});
