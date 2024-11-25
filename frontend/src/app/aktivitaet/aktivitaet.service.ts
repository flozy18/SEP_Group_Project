import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from "rxjs";
import { ActivityRequest, ApiResponse } from "./aktivitaet.interface";

@Injectable({
  providedIn: 'root'
})

export class AktivitaetService {
  private apiUrl = 'http://localhost:8080/activity/create';
  constructor(private http: HttpClient) {}

  // Methode zum Senden der Aktivitätsdaten
  createActivity(activityRequest: ActivityRequest): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(this.apiUrl, activityRequest);
  }
}

