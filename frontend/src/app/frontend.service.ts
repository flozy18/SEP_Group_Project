import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class FrontendService {
  private apiUrl = 'https://http://localhost:63342';

  constructor(private http: HttpClient) {}

  // GET-Methode zum Abrufen von Daten
  getData(): Observable<any> {
    return this.http.get(this.apiUrl);
  }

  // POST-Methode zum Senden von Daten
  postData(data: any): Observable<any> {
    return this.http.post(this.apiUrl, data);
  }

  // PUT-Methode zum Aktualisieren von Daten
  updateData(id: string, data: any): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}`, data);
  }

  // DELETE-Methode zum Löschen von Daten
  deleteData(id: string): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`);
  }
}


