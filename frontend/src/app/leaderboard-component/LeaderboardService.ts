import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface LeaderboardResponse {
  username: string;
  totalLikes: number;
  totalActivities: number;
  totalDuration: number;
  totalDistance: number;
  averageSpeed: number;
  totalCalories: number;
  totalElevation: number;
  maxAverageSpeed: number;
}

@Injectable({
  providedIn: 'root',
})
export class LeaderboardService {
  private baseUrl = 'http://localhost:8080/user/profile/leaderboard';

  constructor(private http: HttpClient) {}

  getLeaderboard(): Observable<LeaderboardResponse[]> {
    return this.http.get<LeaderboardResponse[]>(this.baseUrl);
  }
}
