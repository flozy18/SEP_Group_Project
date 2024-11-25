import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { RegistrationRequest } from './admin.interface';

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private apiUrl = 'http://localhost:8080/register';

  constructor(private http: HttpClient) {}

  // Methode zum Senden der Registrierungsdaten
  registerAdmin(registrationRequest: RegistrationRequest): Observable<RegistrationRequest> {
    return this.http.post<RegistrationRequest>(this.apiUrl, registrationRequest);
  }
}
