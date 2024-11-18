import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { RegistrationRequest } from './benutzer.interface';

@Injectable({
  providedIn: 'root'
})
export class BenutzerService {
  private apiUrl = 'http://localhost:8080/user/register';
  private testUrl = 'http://localhost:8080/user/test';

  constructor(private http: HttpClient) {}

  // Methode zum Senden der Registrierungsdaten
  registerUser(formData: FormData): Observable<any> {
   console.log("about to post to " + this.apiUrl);
   return this.http.post<any>(this.apiUrl, formData);
  }
}
