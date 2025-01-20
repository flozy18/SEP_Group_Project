import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LikeService {
  private apiUrl = 'http://localhost:8080/socialFeed';

  constructor(private http: HttpClient) {}

  getLikes(socialFeedEntryId: number){
    return this.http.get<number[]>(`${this.apiUrl}/${socialFeedEntryId}/likes`);
  }

  async addLike(socialFeedEntryId: number, userId: number) {
    this.http.post<string>(`${this.apiUrl}/${socialFeedEntryId}/addALike/${userId}`, {});
  }

  async removeLike(socialFeedEntryId: number, userId: number) {
    this.http.delete<string>(`${this.apiUrl}/${socialFeedEntryId}/removeALike/${userId}`);
  }
}
