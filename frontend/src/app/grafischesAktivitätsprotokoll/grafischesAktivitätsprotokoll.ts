import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CurrentUserService } from "../current-user-service/current-user.service";
import { Chart } from 'chart.js';
import {FormsModule} from "@angular/forms";
import {CommonModule} from "@angular/common";

@Component({
  selector: 'app-activity-log',
  templateUrl: './grafischesAktivitätsprotokoll.html',
  standalone: true,
  imports: [
    FormsModule,CommonModule
  ],
  styleUrls: ['./grafischesAktivitätsprotokoll.css']
})
export class ActivityLogComponent implements OnInit {
  selectedYear: number = 2024; // Standardjahr
  years: number[] = [2023, 2024, 2025]; // Verfügbare Jahre
  months: string[] = ["Jan", "Feb", "Mär", "Apr", "Mai", "Jun", "Jul", "Aug", "Sep", "Okt", "Nov", "Dez"];
  data: any; // Die empfangenen Daten
  statistics = [
    { label: 'Anzahl der Aktivitäten', id: 'activityChart', key: 'activityCount' },
    { label: 'Gesamtdauer (Minuten)', id: 'durationChart', key: 'totalDuration' },
    { label: 'Gesamtdistanz (km)', id: 'distanceChart', key: 'totalDistance' },
    { label: 'Durchschnittsgeschwindigkeit (km/h)', id: 'speedChart', key: 'averageSpeed' },
    { label: 'Maximale Geschwindigkeit (km/h)', id: 'maxSpeedChart', key: 'maxSpeed' },
    { label: 'Verbrannte Kalorien', id: 'caloriesChart', key: 'caloriesBurned' },
    { label: 'Erklommene Höhe (m)', id: 'elevationChart', key: 'elevationGain' }
  ];
  charts: any[] = [];

  constructor(
    private http: HttpClient,
    private currentUserService: CurrentUserService  // Injizieren des Services
  ) { }

  ngOnInit() {
    const userId = this.currentUserService.getUserId();  // Abrufen der userId
    if (userId) {
      this.fetchData(this.selectedYear, userId);  // Übergeben der userId bei der API-Anfrage
    } else {
      console.error('User ID ist nicht verfügbar');
    }
  }

  // API-Aufruf, um die Daten zu holen, und Übergabe der userId als Parameter
  fetchData(userId: number, year: number) {
    const apiUrl = `http://localhost:8080/activity/yearly/${userId}/${year}`;
    this.http.get(apiUrl).subscribe((response: any) => {
      this.data = response;
      this.updateCharts();
    }, (error) => {
      console.error('Fehler beim Abrufen der Daten:', error);
    });
  }

  // Diagramme für jede Statistik aktualisieren
  updateCharts() {
    // Alle bestehenden Diagramme zerstören, bevor neue erstellt werden
    this.charts.forEach(chart => chart.destroy());
    this.charts = []; // Leeren des Arrays, bevor neue Charts hinzugefügt werden

    // Für jede Statistik ein eigenes Diagramm erstellen
    this.statistics.forEach(stat => {
      const canvas = <HTMLCanvasElement>document.getElementById(stat.id);
      if (canvas) {
        const ctx = canvas.getContext('2d');
        if (ctx) {
          const chart = new Chart(ctx, {
            type: 'bar',  // Balkendiagramm
            data: {
              labels: this.months,
              datasets: [{
                label: stat.label,
                data: this.data[stat.key],
                backgroundColor: 'rgba(54, 162, 235, 0.5)',
                borderColor: 'rgba(54, 162, 235, 1)',
                borderWidth: 1
              }]
            },
            options: {
              scales: {
                y: {
                  beginAtZero: true
                }
              }
            }
          });

          this.charts.push(chart);
        } else {
          console.error('Konnte den 2D-Kontext für Canvas nicht abrufen:', stat.id);
        }
      } else {
        console.error('Canvas-Element nicht gefunden für ID:', stat.id);
      }
    });
  }

  // Wenn das Jahr gewechselt wird, Daten erneut holen
  onYearChange(year: number) {
    const userId = this.currentUserService.getUserId();  // Abrufen der userId
    if (userId) {
      this.fetchData(year, userId);  // API-Aufruf mit der neuen year und userId
    } else {
      console.error('User ID ist nicht verfügbar');
    }
  }
}
