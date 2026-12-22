import { beforeEach, describe, expect, it } from '@jest/globals';
import { TestBed } from '@angular/core/testing';

import { SessionService } from './session.service';
import { SessionInformation } from '../models/sessionInformation.interface';

describe('SessionService', () => {
  let service: SessionService;

  const mockUser: SessionInformation = {
    token: 'mock-jwt-token',
    type: 'Bearer',
    id: 1,
    username: 'test@example.com',
    firstName: 'John',
    lastName: 'Doe',
    admin: false
  };

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SessionService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should be logged out initially', () => {
    expect(service.isLogged).toBe(false);
  });

  it('should have no session information initially', () => {
    expect(service.sessionInformation).toBeUndefined();
  });

  it('should set the logged-in state to true on login', () => {
    service.logIn(mockUser);

    expect(service.isLogged).toBe(true);
  });

  it('should store user information on login', () => {
    service.logIn(mockUser);

    expect(service.sessionInformation).toEqual(mockUser);
  });

  it('should set the logged-in state to false on logout', () => {
    service.logIn(mockUser);
    service.logOut();

    expect(service.isLogged).toBe(false);
  });

  it('should clear user information on logout', () => {
    service.logIn(mockUser);
    service.logOut();

    expect(service.sessionInformation).toBeUndefined();
  });

  it('should emit authentication state changes', () => {
    const states: boolean[] = [];

    const subscription = service.$isLogged().subscribe(
      state => states.push(state)
    );

    service.logIn(mockUser);
    service.logOut();

    expect(states).toEqual([false, true, false]);

    subscription.unsubscribe();
  });
});
