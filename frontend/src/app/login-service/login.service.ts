import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {LoginRequest} from "./login-service.interface";

@Injectable({
  providedIn: 'root'
})
export class LoginService {
  private apiUrl = 'http://localhost:8080/user/login';

  constructor(private http: HttpClient) {}

  // Methode zum Senden der Registrierungsdaten
  loginUser(loginRequest: LoginRequest): Observable<LoginRequest> {
    return this.http.post<LoginRequest>(this.apiUrl, loginRequest);
  }
}
