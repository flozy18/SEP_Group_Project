import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import {RegistrationRequest} from "../Benutzer Registrierung/benutzer.interface";
import {Observable} from "rxjs";
import {ActivityRequest} from "./aktivitaet.interface";

@Injectable({
  providedIn: 'root'
})

export class AktivitaetService {
  private apiUrl = 'http://localhost:8080/activity/createActivity';
  constructor(private http: HttpClient) {}

  // Methode zum Senden der Aktivitätsdaten
  createActivity(activityRequest: ActivityRequest): Observable<ActivityRequest> {
    return this.http.post<ActivityRequest>(this.apiUrl, activityRequest);
  }
}

