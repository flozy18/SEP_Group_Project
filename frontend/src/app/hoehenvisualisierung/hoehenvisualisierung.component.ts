import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import Chart from 'chart.js/auto';

@Component({
  selector: 'app-hoehenvisualisierung',
  templateUrl: './hoehenvisualisierung.component.html',
  styleUrls: ['./hoehenvisualisierung.component.scss'],
  standalone: true
})
export class ActivityChartComponent implements OnInit {

  // Variable für die Aktivitätsdaten
  activityData: any = {};

  chart: any;

  // URL des Backends, von dem die Daten abgerufen werden
  private apiUrl = 'https://deine-backend-url.com/aktivitaet'; // Ersetze mit deiner URL

  constructor(private http: HttpClient) { }

  ngOnInit(): void {
    // Hole die Daten vom Backend
    this.fetchActivityData();
  }

  // Funktion zum Abrufen der Aktivitätsdaten
  fetchActivityData(): void {
    this.http.get<any>(this.apiUrl)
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
    const timestamps = this.activityData.gpsData.map((data: any) => data.timestamp);
    const elevations = this.activityData.gpsData.map((data: any) => data.elevation);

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
          borderColor: '#4CAF50',
          fill: false,
          pointRadius: 8,
          pointHoverRadius: 12,
          pointHoverBackgroundColor: '#FF5722',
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
        onHover: (event: any, chartElement: any) => {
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
      <strong>Name:</strong> ${activity.name}<br>
      <strong>Typ:</strong> ${activity.type}<br>
      <strong>Gesamtdauer:</strong> ${activity.duration}<br>
      <strong>Gesamtdistanz:</strong> ${activity.distance}<br>
      <strong>Durchschnittsgeschwindigkeit:</strong> ${activity.avgSpeed}<br>
      <strong>Erklommene Höhe:</strong> ${activity.totalClimbed}<br>
      <strong>Verbrannte Kalorien:</strong> ${activity.burnedCalories}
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
