import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CurrentUserService} from "../current-user-service/current-user.service";
import {HttpParams} from "@angular/common/http";

@Injectable({
  providedIn: 'root',
})
export class KommentarService {
  private apiUrl = 'http://localhost:8080/socialFeed'; // Replace with your backend URL

  constructor(private http: HttpClient, private currentUserService: CurrentUserService) {}


  // Kommentare laden nach Aktivitäts-ID
  getCommentsByActivityId(activityId: number): Observable<any[]> {
    const url = `${this.apiUrl}/activity/${activityId}/comments`;
    return this.http.get<any[]>(url);
  }


  addCommentbySocialFeedEntry(socialFeedEntryId: number, content: string): Observable<void> {
    const authorId = this.currentUserService.getUserId(); // Abrufen der aktuellen Benutzer-ID
    const url = `${this.apiUrl}/${socialFeedEntryId}/addAComment/${authorId}`;
    const params = new HttpParams().set('content', content); // Als Query-Parameter senden
    return this.http.post<void>(url, null, { params });
  }


  removeComment(commentId: number): Observable<void> {
    const removerId = this.currentUserService.getUserId(); // Aktuelle Benutzer-ID abrufen
    return this.http.delete<void>(
        `${this.apiUrl}/removeAComment/${commentId}/${removerId}`,
        {}
    );
  }
}
