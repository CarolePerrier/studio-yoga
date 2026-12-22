import { describe, beforeEach, afterEach, it, expect, jest } from '@jest/globals';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { SessionApiService } from './session-api.service';
import { Session } from '../models/session.interface';
import { SessionRequest } from '../models/sessionRequest.interface';

describe('SessionApiService', () => {
  let service: SessionApiService;
  let httpMock: HttpTestingController;

  const sessionRequest: SessionRequest = {
    name: 'Morning Yoga',
    description: 'Yoga session for beginners',
    date: '2027-01-15',
    teacher_id: 1
  };

  const session: Session = {
    id: 1,
    ...sessionRequest,
    users: [2]
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        SessionApiService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(SessionApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should retrieve all sessions', () => {
    service.all().subscribe(response => {
      expect(response).toEqual([session]);
    });

    const req = httpMock.expectOne('api/session');

    expect(req.request.method).toBe('GET');

    req.flush([session]);
  });

  it('should retrieve an empty list of sessions', () => {
    service.all().subscribe(response => {
      expect(response).toEqual([]);
    });

    const req = httpMock.expectOne('api/session');

    expect(req.request.method).toBe('GET');

    req.flush([]);
  });

  it('should retrieve a session by id', () => {
    service.detail('1').subscribe(response => {
      expect(response).toEqual(session);
    });

    const req = httpMock.expectOne('api/session/1');

    expect(req.request.method).toBe('GET');

    req.flush(session);
  });

  it('should handle a session not found error', () => {
    const errorHandler = jest.fn();

    service.detail('999').subscribe({
      error: errorHandler
    });

    const req = httpMock.expectOne('api/session/999');

    req.flush(null, {
      status: 404,
      statusText: 'Not Found'
    });

    expect(errorHandler).toHaveBeenCalledWith(
      expect.objectContaining({ status: 404 })
    );
  });

  it('should create a session', () => {
    service.create(sessionRequest).subscribe(response => {
      expect(response).toEqual(session);
    });

    const req = httpMock.expectOne('api/session');

    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(sessionRequest);

    req.flush(session);
  });

  it('should update a session', () => {
    const updatedRequest: SessionRequest = {
      ...sessionRequest,
      name: 'Evening Yoga'
    };

    const updatedSession: Session = {
      ...session,
      ...updatedRequest
    };

    service.update('1', updatedRequest).subscribe(response => {
      expect(response).toEqual(updatedSession);
    });

    const req = httpMock.expectOne('api/session/1');

    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(updatedRequest);

    req.flush(updatedSession);
  });

  it('should delete a session', () => {
    const responseHandler = jest.fn();

    service.delete('1').subscribe(responseHandler);

    const req = httpMock.expectOne('api/session/1');

    expect(req.request.method).toBe('DELETE');

    req.flush(null);

    expect(responseHandler).toHaveBeenCalledTimes(1);
  });

  it('should participate in a session', () => {
    const responseHandler = jest.fn();

    service.participate('1', '2').subscribe(responseHandler);

    const req = httpMock.expectOne(
      'api/session/1/participate/2'
    );

    expect(req.request.method).toBe('POST');
    expect(req.request.body).toBeNull();

    req.flush(null);

    expect(responseHandler).toHaveBeenCalledTimes(1);
  });

  it('should cancel participation in a session', () => {
    const responseHandler = jest.fn();

    service.unParticipate('1', '2').subscribe(responseHandler);

    const req = httpMock.expectOne(
      'api/session/1/participate/2'
    );

    expect(req.request.method).toBe('DELETE');

    req.flush(null);

    expect(responseHandler).toHaveBeenCalledTimes(1);
  });

  it('should handle a forbidden session creation error', () => {
    const errorHandler = jest.fn();

    service.create(sessionRequest).subscribe({
      error: errorHandler
    });

    const req = httpMock.expectOne('api/session');

    req.flush(null, {
      status: 403,
      statusText: 'Forbidden'
    });

    expect(errorHandler).toHaveBeenCalledWith(
      expect.objectContaining({ status: 403 })
    );
  });

  it('should handle an already existing participation error', () => {
    const errorHandler = jest.fn();

    service.participate('1', '2').subscribe({
      error: errorHandler
    });

    const req = httpMock.expectOne(
      'api/session/1/participate/2'
    );

    req.flush(null, {
      status: 400,
      statusText: 'Bad Request'
    });

    expect(errorHandler).toHaveBeenCalledWith(
      expect.objectContaining({ status: 400 })
    );
  });
});
