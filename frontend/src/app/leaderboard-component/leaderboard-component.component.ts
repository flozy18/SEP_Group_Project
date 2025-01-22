import { Component, OnInit } from '@angular/core';
import { LeaderboardService } from './LeaderboardService';
import { LeaderboardResponse } from './LeaderboardService';
import { CommonModule } from '@angular/common';
import {CurrentUserService} from "../current-user-service/current-user.service";
import {HttpClient} from "@angular/common/http";

@Component({
  selector: 'app-leaderboard',
  templateUrl: './leaderboard-component.component.html',
  styleUrls: ['./leaderboard-component.component.scss'],
  standalone: true,
  imports: [CommonModule],
})
export class LeaderboardComponent implements OnInit {
  leaderboardData: LeaderboardResponse[] = [];
  loading = true;
  errorMessage = '';
  sortDirections: { [key: number]: boolean } = {}; // True = Ascending, False = Descending
  totalLikes: number = 0;

  constructor(private leaderboardService: LeaderboardService, private currentUserService: CurrentUserService, private http: HttpClient) {}

  ngOnInit(): void {
    this.initializeSortDirections();
    this.loadLeaderboard();
    this.getTotalLikes();
  }

  loadLeaderboard(): void {
    this.leaderboardService.getLeaderboard().subscribe({
      next: (data) => {
        this.leaderboardData = data.map(item => this.roundNumericFields(item));
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = 'Fehler beim Laden des Leaderboards.';
        console.error('API-Fehler:', error);
        this.loading = false;
      },
    });
  }

  initializeSortDirections(): void {
    const columnCount = 8; // Anzahl der Spalten
    for (let i = 0; i < columnCount; i++) {
      this.sortDirections[i] = true; // Standard: Aufsteigend
    }
  }

  sortTable(columnIndex: number): void {
    const columnKey = this.getColumnKey(columnIndex);

    // Toggle the sort direction for the selected column
    this.sortDirections[columnIndex] = !this.sortDirections[columnIndex];

    const ascending = this.sortDirections[columnIndex];

    this.leaderboardData.sort((a, b) => {
      const valueA = a[columnKey as keyof LeaderboardResponse];
      const valueB = b[columnKey as keyof LeaderboardResponse];

      // Handle undefined or null values
      if (valueA == null && valueB == null) return 0;
      if (valueA == null) return ascending ? -1 : 1;
      if (valueB == null) return ascending ? 1 : -1;

      // Compare numbers with rounding to two decimal places
      if (typeof valueA === 'number' && typeof valueB === 'number') {
        const roundedA = Math.floor(valueA * 100) / 100;
        const roundedB = Math.floor(valueB * 100) / 100;
        return ascending ? roundedA - roundedB : roundedB - roundedA;
      }

      // Compare strings (case-insensitive)
      if (typeof valueA === 'string' && typeof valueB === 'string') {
        return ascending ? valueA.localeCompare(valueB) : valueB.localeCompare(valueA);
      }

      // Fallback for other types (e.g., mixed types)
      return 0;
    });
  }

  private getColumnKey(index: number): keyof LeaderboardResponse {
    const columnKeys: (keyof LeaderboardResponse)[] = [
      'username',
      'totalActivities',
      'totalDuration',
      'totalDistance',
      'averageSpeed',
      'totalCalories',
      'totalElevation',
      'maxAverageSpeed',
    ];
    return columnKeys[index];
  }

  private getTotalLikes() {
    const userId = Number(this.currentUserService.getUserId());

    this.http.get<number>(`http://localhost:8080/socialFeed/user/${userId}/likes`).subscribe((data) => {
      this.totalLikes = data;
    });
  }

  private roundNumericFields(item: LeaderboardResponse): LeaderboardResponse {
    const keysToRound: (keyof LeaderboardResponse)[] = [
      'totalDistance',
      'averageSpeed',
      'totalCalories',
      'totalElevation',
      'maxAverageSpeed'
    ];
    keysToRound.forEach((key) => {
      const value = item[key];
      if (typeof value === 'number') {
        // @ts-ignore
        item[key] = Math.floor(value * 100) / 100;
      }
    });
    return item;
  }
}
