import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LoginRequest } from './login-service.interface';

@Injectable({
  providedIn: 'root'
})
export class LoginService {
  private apiUrl = 'http://localhost:8080/user/login';

  constructor(private http: HttpClient) {}

  // API-Aufruf für Login
  loginUser(loginRequest: LoginRequest): Observable<any> {
    return this.http.post<any>(this.apiUrl, loginRequest);
  }

  // Daten im SessionStorage speichern
  setSession(userID: string, activityID: string): void {
    sessionStorage.setItem('userID', userID);
  }

  // Daten aus dem SessionStorage abrufen
  getUserID(): string | null {
    return sessionStorage.getItem('userID');
  }


  // Session löschen
  clearSession(): void {
    sessionStorage.clear();
  }
}

