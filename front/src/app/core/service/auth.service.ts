import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { LoginRequest } from '../models/loginRequest.interface';
import { RegisterRequest } from '../models/registerRequest.interface';
import { SessionInformation } from '../models/sessionInformation.interface';
import { MessageResponse } from '../models/messageResponse.interface';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly pathService = '/api/auth';

  constructor(private readonly httpClient: HttpClient) { }

  public register(registerRequest: RegisterRequest): Observable<MessageResponse> {
    return this.httpClient.post<MessageResponse>(
      `${this.pathService}/register`,
      registerRequest
    );
  }

  public login(loginRequest: LoginRequest): Observable<SessionInformation> {
    return this.httpClient.post<SessionInformation>(
      `${this.pathService}/login`,
      loginRequest
    );
  }
}
