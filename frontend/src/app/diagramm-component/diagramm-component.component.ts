import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Chart } from 'chart.js/auto';
import { ActivatedRoute } from "@angular/router";
import { ActivityElevationResponse } from "./diagramm-models";

@Component({
  selector: 'app-diagramm-component',
  templateUrl: './diagramm-component.component.html',
  styleUrl: './diagramm-component.component.scss',
  standalone: true,
})
export class DiagrammComponentComponent implements OnInit {
  // Variable für die Aktivitätsdaten
  activityData!: ActivityElevationResponse;
  activityId!: number;
  chart: any;

  // URL des Backends, von dem die Daten abgerufen werden
  private apiUrl = 'http://localhost:8080/activity/elevation'; // Ersetze mit deiner URL

  constructor(private http: HttpClient, private activatedRoute: ActivatedRoute) { }

  ngOnInit(): void {
    // Hole die Daten vom Backend
    this.activatedRoute.params.subscribe((params) => {
      this.activityId = params['activityId'];
      this.fetchActivityData();
    })
  }

  // Funktion zum Abrufen der Aktivitätsdaten
  fetchActivityData(): void {
    this.http.get<any>(`${this.apiUrl}/${this.activityId}`)
      .subscribe(
        (data) => {
          this.activityData = data;
          this.createChart();  // Erstelle das Diagramm, sobald die Daten abgerufen wurden
        },
        (error) => {
          console.error('Fehler beim Abrufen der Aktivitätsdaten:', error);
        }
      );
  }

  // Funktion zum Erstellen des Diagramms
  createChart(): void {
    const elevationPoints = this.activityData.elevationPoints;
    let timestamps: Date[] = [];
    let elevations: number[] = [];

    elevationPoints.forEach(ep => {
      timestamps.push(ep.timestamp);
      elevations.push(ep.elevation);
    });

    const ctx = document.getElementById('elevationChart') as HTMLCanvasElement;

    if (this.chart) {
      this.chart.destroy();
    }

    this.chart = new Chart(ctx.getContext('2d')!, {
      type: 'line',
      data: {
        labels: timestamps,
        datasets: [{
          label: 'Höhenänderung (m)',
          data: elevations,
          borderColor: '#1f2023',
          fill: false,
          pointRadius: 4,
          pointHoverRadius: 8,
          pointHoverBackgroundColor: '#d4d8dc',
        }]
      },
      options: {
        responsive: true,
        interaction: {
          mode: 'nearest',  // Tooltip und Interaktion werden für den nächsten Punkt ausgelöst
          intersect: false,  // Tooltip wird auch angezeigt, wenn die Maus den Punkt nicht direkt berührt
        },
        plugins: {
          tooltip: {
            enabled: false  // Deaktiviere das eingebaute Tooltip (wird über das Popup ersetzt)
          }
        },
        onClick: (event: any, chartElement: any) => {
          if (chartElement.length > 0) {
            const index = chartElement[0]._index;
            this.showPopup(index); // Zeige Popup beim Hover über einen Punkt
          } else {
            this.closePopup(); // Schließe Popup, wenn der Hover nicht auf einem Punkt ist
          }
        },
      }
    });


  }

  // Zeige Popup mit Aktivitätsdetails
  showPopup(index: number): void {
    const activity = this.activityData;
    const content = `
      <strong>Name:</strong> ${activity.activityName}<br>
      <strong>Typ:</strong> ${activity.activityType}<br>
      <strong>Gesamtdauer:</strong> ${activity.totalDuration}<br>
      <strong>Gesamtdistanz:</strong> ${activity.totalDistance}<br>
      <strong>Durchschnittsgeschwindigkeit:</strong> ${activity.avgSpeed}<br>
      <strong>Erklommene Höhe:</strong> ${activity.totalHeightGain}<br>
      <strong>Verbrannte Kalorien:</strong> ${activity.caloriesBurned}<br>
      <strong>Likes:</strong> ${activity.totalLikes}
    `;
    document.getElementById('popup-details')!.innerHTML = content;
    document.getElementById('popup')!.style.display = 'block';
    document.getElementById('overlay')!.style.display = 'block';
  }

  // Schließe das Popup
  closePopup(): void {
    document.getElementById('popup')!.style.display = 'none';
    document.getElementById('overlay')!.style.display = 'none';
  }
}
