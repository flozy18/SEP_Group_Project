import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LikeService {
  private apiUrl = 'http://localhost:8080/socialFeed';

  constructor(private http: HttpClient) {}

  getLikes(entryId: number): Observable<number[]> {
    return this.http.get<number[]>(`${this.apiUrl}/${entryId}/likes`);
  }

  addLike(entryId: number, userId: number): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/${entryId}/addALike/${userId}`, {});
  }

  removeLike(entryId: number, userId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${entryId}/removeALike/${userId}`);
  }
}
