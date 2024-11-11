import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class AktivitaetService {
  private apiUrl = 'http://localhost:8080/register';
  constructor(private http: HttpClient) {}
}

