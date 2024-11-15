import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { RegistrationRequest } from './benutzer.interface';

@Injectable({
  providedIn: 'root'
})
export class BenutzerService {
  private apiUrl = 'http://localhost:8080/user/register';

  constructor(private http: HttpClient) {}

  // Methode zum Senden der Registrierungsdaten
  registerUser(registrationRequest: RegistrationRequest): Observable<RegistrationRequest> {
    return this.http.post<RegistrationRequest>(this.apiUrl, registrationRequest);
  }
}
