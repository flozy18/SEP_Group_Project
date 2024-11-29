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
      try {
        sessionStorage.setItem('userID', userID);
      } catch (error) {
        console.error('Fehler beim Speichern im sessionStorage:', error);
      }
    }
  }

// Daten aus dem SessionStorage abrufen
  getUserID(): string | null {
    if (isPlatformBrowser(this.platformId)) {
      try {
        return sessionStorage.getItem('userID');
      } catch (error) {
        console.error('Fehler beim Abrufen aus sessionStorage:', error);
        return null;
      }
    }
    return null;
  }

// Session löschen
  clearSession(): void {
    if (isPlatformBrowser(this.platformId)) {
      try {
        sessionStorage.clear();
      } catch (error) {
        console.error('Fehler beim Löschen des sessionStorage:', error);
      }
    }
  }

}
