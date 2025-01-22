import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LikeService {
  private apiUrl = 'http://localhost:8080/socialFeed';

  constructor(private http: HttpClient) {}

  getLikes(socialFeedEntryId: number): Observable<number[]> {
    return this.http.get<number[]>(`${this.apiUrl}/${socialFeedEntryId}/likes`);
  }

  addLike(socialFeedEntryId: number, userId: number): Observable<string> {
    return this.http.post<string>(`${this.apiUrl}/${socialFeedEntryId}/addALike/${userId}`, {});
  }

  removeLike(socialFeedEntryId: number, userId: number): Observable<string> {
    return this.http.delete<string>(`${this.apiUrl}/${socialFeedEntryId}/removeALike/${userId}`);
  }
}
