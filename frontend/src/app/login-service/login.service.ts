import { Injectable, Inject, PLATFORM_ID } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LoginRequest } from './login-service.interface';
import { isPlatformBrowser } from '@angular/common';

@Injectable({
  providedIn: 'root'
})
export class LoginService {
  private apiUrl = 'http://localhost:8080/user/login';

  constructor(private http: HttpClient, @Inject(PLATFORM_ID) private platformId: Object) {}

  // API-Aufruf für Login
  loginUser(loginRequest: LoginRequest): Observable<any> {
    return this.http.post<any>(this.apiUrl, loginRequest);
  }

  // Daten im SessionStorage speichern
  setSession(userID: string): void {
    if (isPlatformBrowser(this.platformId)) {
      sessionStorage.setItem('userID', userID);
    }
  }

  // Daten aus dem SessionStorage abrufen
  getUserID(): string | null {
    if (isPlatformBrowser(this.platformId)) {
      return sessionStorage.getItem('userID');
    }
    return null;  // Rückgabe null, wenn nicht im Browser
  }

  // Session löschen
  clearSession(): void {
    if (isPlatformBrowser(this.platformId)) {
      sessionStorage.clear();
    }
  }
}
