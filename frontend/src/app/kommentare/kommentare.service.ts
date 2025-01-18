import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from "rxjs";
import {CurrentUserService} from "../current-user-service/current-user.service";

@Injectable({
  providedIn: 'root'
})
export class KommentareService {
  private apiUrl = 'http://localhost:8080/socialFeed';

  constructor(private http: HttpClient, private currentUserService: CurrentUserService) {}

  // Kommentare laden nach Aktivitäts-ID
  getCommentsByActivityId(activityId: number): Observable<any[]> {
    const url = `${this.apiUrl}/activity/${activityId}/comments`;
    return this.http.get<any[]>(url);
  }

  // Kommentar hinzufügen
  addComment(socialFeedEntryId: number, content: string): Observable<void> {
    const authorId = this.currentUserService.getUserId(); // Aktuelle Benutzer-ID abrufen
    const url = `${this.apiUrl}/${socialFeedEntryId}/addAComment/${authorId}`;
    const params = { content };
    return this.http.post<void>(url, {}, { params });
  }

  // **Kommentar entfernen**
  removeComment(commentId: number): Observable<void> {
    const removerId = this.currentUserService.getUserId(); // Aktuelle Benutzer-ID abrufen
    const url = `${this.apiUrl}/removeAComment/${commentId}/${removerId}`;
    return this.http.put<void>(url, {});
  }
}
