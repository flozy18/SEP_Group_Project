import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TwoFactorRequest } from "./zweifaktor-service.interface";

@Injectable({
  providedIn: 'root'
})
export class ZweifaktorService {
  private apiUrl = 'http://localhost:8080/user/verify-2fa';

  constructor(private http: HttpClient) {}

  // Methode zum Senden der Registrierungsdaten
  onSubmit(TwoFactorRequest: TwoFactorRequest): Observable<TwoFactorRequest> {
    return this.http.post<TwoFactorRequest>(this.apiUrl, TwoFactorRequest);
  }
}
