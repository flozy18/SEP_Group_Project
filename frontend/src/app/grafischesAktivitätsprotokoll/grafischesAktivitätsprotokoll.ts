import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CurrentUserService } from "../current-user-service/current-user.service";
import { Chart } from 'chart.js';
import { FormsModule } from "@angular/forms";
import { CommonModule } from "@angular/common";

interface MonthlyData {
  activityCount: number;
  totalDuration: number;
  totalDistance: number;
  averageSpeed: number;
  maxSpeed: number;
  caloriesBurned: number;
  elevationGain: number;
}

// Zuerst ein Interface für die Response erstellen
interface YearlyStatsResponse {
  monthlyStats: MonthlyData[];
}

@Component({
  selector: 'app-activity-log',
  templateUrl: './grafischesAktivitätsprotokoll.html',
  standalone: true,
  imports: [
    FormsModule, CommonModule
  ],
  styleUrls: ['./grafischesAktivitätsprotokoll.css']
})
export class ActivityLogComponent implements OnInit {
  selectedYear: number = 2024; // Standardjahr
  years: number[] = [2019, 2020, 2021, 2022, 2023, 2024, 2025]; // Verfügbare Jahre
  months: string[] = ["Jan", "Feb", "Mär", "Apr", "Mai", "Jun", "Jul", "Aug", "Sep", "Okt", "Nov", "Dez"];
  data: any[] = []; // Array für die empfangenen Monatsdaten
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
    private currentUserService: CurrentUserService // Injizieren des Services
  ) { }

  ngOnInit() {
    const userId = this.currentUserService.getUserId(); // Abrufen der userId
    if (userId) {
      this.fetchData(this.selectedYear, userId);

    } else {
      console.error('User ID ist nicht verfügbar');
    }
  }

  fetchData(year: number, userId: number) {
    const apiUrl = `http://localhost:8080/activity/yearly/${userId}/${year}`;
    this.http.get<YearlyStatsResponse>(apiUrl).subscribe(
      (response: YearlyStatsResponse) => {
        if (response.monthlyStats && response.monthlyStats.length > 0) {
          this.data = response.monthlyStats;
          this.updateCharts();
        } else {
          alert('Die Daten sind leer oder nicht verfügbar.');
        }
      },
      (error) => {
        console.error('Fehler beim Abrufen der Daten:', error);
        alert('Es gab einen Fehler beim Abrufen der Daten.Ggf bestehen keine Einträgefür dieses Jahr');
        this.data = [];
        this.updateCharts();
      }
    );
  }



  updateCharts() {
    // Alle bestehenden Diagramme zerstören
    this.charts.forEach(chart => chart.destroy());
    this.charts = []; // Leeren des Arrays, bevor neue Charts hinzugefügt werden

    this.statistics.forEach(stat => {
      const canvas = <HTMLCanvasElement>document.getElementById(stat.id);
      if (canvas) {
        const ctx = canvas.getContext('2d');
        if (ctx) {
          // Maximale Höhe für diese Statistik berechnen
          const statMaxValue = Math.max(...this.data.map(monthData => monthData[stat.key]));

          const chart = new Chart(ctx, {
            type: 'bar', // Balkendiagramm
            data: {
              labels: this.months,
              datasets: [{
                label: stat.label,
                data: this.data.map(monthData => monthData[stat.key]), // Originaldaten verwenden
                backgroundColor: 'rgba(54, 162, 235, 0.5)',
                borderColor: 'rgba(54, 162, 235, 1)',
                borderWidth: 1
              }]
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              scales: {
                y: {
                  beginAtZero: true,
                  max: statMaxValue > 0 ? statMaxValue : 10 // Sicherstellen, dass der Maximalwert nie 0 ist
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
    const userId = this.currentUserService.getUserId(); // Abrufen der userId
    if (userId) {
      this.fetchData(year, userId); // API-Aufruf mit der neuen year und userId
    } else {
      console.error('User ID ist nicht verfügbar');
    }
  }
}
