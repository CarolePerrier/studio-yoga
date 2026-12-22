import { afterEach, beforeEach, describe, expect, it } from '@jest/globals';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { TeacherService } from './teacher.service';
import { Teacher } from '../models/teacher.interface';

describe('TeacherService', () => {
  let service: TeacherService;
  let httpTestingController: HttpTestingController;

  const mockTeacher: Teacher = {
    id: 1,
    firstName: 'Sophie',
    lastName: 'Martin',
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

    service = TestBed.inject(TeacherService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should retrieve all teachers', () => {
    const teachers: Teacher[] = [mockTeacher];

    service.all().subscribe(response => {
      expect(response).toEqual(teachers);
    });

    const request = httpTestingController.expectOne('/api/teacher');

    expect(request.request.method).toBe('GET');

    request.flush(teachers);
  });

  it('should retrieve an empty list of teachers', () => {
    service.all().subscribe(response => {
      expect(response).toEqual([]);
    });

    const request = httpTestingController.expectOne('/api/teacher');

    expect(request.request.method).toBe('GET');

    request.flush([]);
  });

  it('should retrieve a teacher by id', () => {
    service.detail('1').subscribe(response => {
      expect(response).toEqual(mockTeacher);
    });

    const request = httpTestingController.expectOne('/api/teacher/1');

    expect(request.request.method).toBe('GET');

    request.flush(mockTeacher);
  });

  it('should handle a teacher not found error', () => {
    expect.assertions(2);

    service.detail('999').subscribe({
      next: () => {
        throw new Error('Expected an HTTP error');
      },
      error: error => {
        expect(error.status).toBe(404);
      }
    });

    const request = httpTestingController.expectOne('/api/teacher/999');

    expect(request.request.method).toBe('GET');

    request.flush(null, {
      status: 404,
      statusText: 'Not Found'
    });
  });
});
