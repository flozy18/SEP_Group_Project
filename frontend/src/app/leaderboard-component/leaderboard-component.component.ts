import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import {CommonModule} from "@angular/common";

// Definiere einen Typ für die Struktur der Benutzerdaten
interface LeaderboardUser {
  username: string;
  activities: number;
  totalDuration: number;
  totalDistance: number;
  totalCalories: number;
  totalElevation: number;
  avgSpeed: number;
  maxSpeed: number;
}

@Component({
  selector: 'app-leaderboard-component',
  templateUrl: './leaderboard-component.component.html',
  styleUrls: ['./leaderboard-component.component.scss'],
  standalone: true,
  imports: [CommonModule],
})
export class LeaderboardComponent implements OnInit {
  leaderboardData: LeaderboardUser[] = []; // Verwende den definierten Typ für das Array

  constructor() {}

  ngOnInit(): void {
    this.fetchLeaderboardData();
  }

  // Funktion zum Abrufen der Daten vom Backend
  async fetchLeaderboardData() {
    try {
      const response = await fetch('https://localhost:8080/user/profile/leaderboard'); // Backend URL
      if (response.ok) {
        this.leaderboardData = await response.json();
      } else {
        console.error('Fehler beim Abrufen der Daten:', response.status);
      }
    } catch (error) {
      console.error('Netzwerkfehler:', error);
    }
  }

  // Funktion zum Sortieren der Tabelle
  sortTable(columnIndex: number): void {
    const isNumericColumn = columnIndex !== 0 && columnIndex !== 5;

    // Bestimme die Schlüsselbezeichnung basierend auf der Spaltennummer
    const columnKey = this.getColumnKey(columnIndex);

    this.leaderboardData.sort((a, b) => {
      let valueA = a[columnKey];
      let valueB = b[columnKey];

      // Sicherstellen, dass numerische Werte als Zahl interpretiert werden
      if (isNumericColumn) {
        valueA = Number(valueA); // Stelle sicher, dass valueA eine Zahl ist
        valueB = Number(valueB); // Stelle sicher, dass valueB eine Zahl ist
        return valueA - valueB;  // Berechne die Differenz zwischen den Zahlen
      } else {
        // Stelle sicher, dass wir localeCompare nur auf Zeichenketten anwenden
        if (typeof valueA === 'string' && typeof valueB === 'string') {
          return valueA.localeCompare(valueB);
        }
        return 0; // Wenn die Werte nicht vom Typ string sind, keine Sortierung vornehmen
      }
    });
  }

  // Hilfsfunktion, um die richtige Schlüsselbezeichnung für jede Spalte zu bekommen
  private getColumnKey(index: number): keyof LeaderboardUser {
    const columnKeys: (keyof LeaderboardUser)[] = [
      'username', 'activities', 'totalDuration', 'totalDistance',
      'totalCalories', 'totalElevation', 'avgSpeed', 'maxSpeed'
    ];
    return columnKeys[index];
  }
}
