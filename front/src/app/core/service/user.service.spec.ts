import { afterEach, beforeEach, describe, expect, it } from '@jest/globals';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { UserService } from './user.service';
import { User } from '../models/user.interface';

describe('UserService', () => {
  let service: UserService;
  let httpTestingController: HttpTestingController;

  const mockUser: User = {
    id: 1,
    email: 'test@example.com',
    firstName: 'John',
    lastName: 'Doe',
    admin: false,
    createdAt: new Date('2026-01-01'),
    updatedAt: new Date('2026-01-01')
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(UserService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should retrieve a user by id', () => {
    expect.assertions(2);

    service.getById('1').subscribe(response => {
      expect(response).toEqual(mockUser);
    });

    const request = httpTestingController.expectOne('api/user/1');

    expect(request.request.method).toBe('GET');

    request.flush(mockUser);
  });

  it('should handle a user not found error', () => {
    expect.assertions(2);

    service.getById('999').subscribe({
      error: error => {
        expect(error.status).toBe(404);
      }
    });

    const request = httpTestingController.expectOne('api/user/999');

    expect(request.request.method).toBe('GET');

    request.flush(null, {
      status: 404,
      statusText: 'Not Found'
    });
  });

  it('should delete a user by id', () => {
    expect.assertions(2);

    service.delete('1').subscribe({
      complete: () => {
        expect(true).toBe(true);
      }
    });

    const request = httpTestingController.expectOne('api/user/1');

    expect(request.request.method).toBe('DELETE');

    request.flush(null, {
      status: 200,
      statusText: 'OK'
    });
  });

  it('should handle a forbidden deletion error', () => {
    expect.assertions(2);

    service.delete('2').subscribe({
      error: error => {
        expect(error.status).toBe(403);
      }
    });

    const request = httpTestingController.expectOne('api/user/2');

    expect(request.request.method).toBe('DELETE');

    request.flush(null, {
      status: 403,
      statusText: 'Forbidden'
    });
  });
});
