import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { tap, catchError, of } from 'rxjs'; // für RxJS-Operatoren

@Component({
  selector: 'app-map-viewer',
  templateUrl: './map.html',
  standalone: true,
  imports: [CommonModule, FormsModule],
  styleUrls: ['./map.scss']
})
export class MapViewerComponent implements OnInit {

  constructor() {}

  ngOnInit(): void {
    this.loadActivity();
  }

  // Funktion zum Abrufen der Bilder als Base64 mit der übergebenen activityId
  getPicture(activityId: string): any {
    // Hier rufst du die Base64-Daten für das Bild ab
    return fetch(`http://localhost:8080/activities/${activityId}/photos`) // Deine API für Bilder
      .then(response => response.json());
  }

  // Funktion zum Abrufen der Aktivitätsdaten und Bilder basierend auf der ID
  loadActivity(): void {
    // Holen des Pfades aus der URL
    const path = window.location.pathname;
    const parts = path.split('/'); // Teilt den Pfad nach "/" auf
    const activityId = parts[parts.length - 1];

    console.log(activityId);  // Gibt die Aktivitäts-ID aus

    // Überprüfen, ob eine gültige Aktivitäts-ID vorhanden ist
    if (!activityId) {
      document.getElementById('error-message')!.textContent = 'Keine Aktivität ausgewählt!';
      const map = this.initializeMap(); // Standardkarte anzeigen
      return;
    }

    // Abrufen der Aktivitätsdaten basierend auf der ID
    this.fetchActivityData(activityId)
      .then(([activityData, activityMapData]) => {
        if (!activityData || !activityMapData) {
          throw new Error('Keine Daten empfangen');
        }

        const photos = activityMapData.photos.map((photoBase64: string) => 'data:image/jpeg;base64,' + photoBase64);

        const map = this.initializeMap(); // Karte initialisieren
        this.showActivityOnMap(map, activityData, activityMapData.coordinates, photos); // Aktivität auf der Karte anzeigen
      })
      .catch(error => {
        console.error('Fehler beim Laden der Aktivitätsdaten:', error);
        document.getElementById('error-message')!.textContent = 'Fehler beim Laden der Aktivitätsdaten. Bitte versuche es später erneut.';
        const map = this.initializeMap(); // Standardkarte anzeigen bei Fehler
      });
  }

  // Funktion zum Abrufen der Aktivitätsdaten basierend auf der ID
  fetchActivityData(activityId: string): Promise<[any, any]> {
    return Promise.all([
      fetch(`http://localhost:8080/activity/getActivity/${activityId}`).then(response => response.json()), // Aktivitätsdaten
      fetch(`http://localhost:8080/activity/map?activityId=${activityId}`).then(response => response.json()) // Koordinaten und Fotos
    ]);
  }

  // Funktion zum Anzeigen der Aktivität auf der Karte
  async showActivityOnMap(map: any, activityData: any, coordinates: any[], activityPhotos: string[]): Promise<void> {
    // Dynamischer Import von Leaflet nur, wenn im Browser
    if (typeof window === 'undefined') {
      console.error('Leaflet ist nur im Browser verfügbar!');
      return;
    }

    const L = (await import('leaflet')).default; // Dynamischer Import von Leaflet

    const latLngs: L.LatLng[] = [];
    const markers: L.Marker[] = [];

    coordinates.forEach((coordinate: any, index: number) => {
      const latLng = L.latLng(coordinate.lat, coordinate.lon);
      latLngs.push(latLng);

      const marker = L.marker(latLng).addTo(map);

      const photoBase64 = activityPhotos[coordinate.photoIndex]; // Hole das Base64-Bild

      const popupContent = `
      <div id="popup-content-${index}">
        <img id="popup-img-${index}" src="${photoBase64}" alt="Bild" style="width: 200px; height: auto;">
        <p><strong>Aktivität:</strong> ${activityData.name}</p>
        <p><strong>Typ:</strong> ${activityData.type}</p>
        <p><strong>Gesamtdauer:</strong> ${activityData.duration}</p>
        <p><strong>Gesamtdistanz:</strong> ${activityData.distance}</p>
        <p><strong>Durchschnittsgeschwindigkeit:</strong> ${activityData.avg_speed}</p>
        <p><strong>Höhenmeter:</strong> ${activityData.elevation_gain}</p>
        <p><strong>Verbrannte Kalorien:</strong> ${activityData.calories_burned}</p>
      </div>
    `;

      marker.bindPopup(popupContent);
      markers.push(marker);
    });

    const polyline = L.polyline(latLngs, { color: 'red', weight: 2, opacity: 0.7 }).addTo(map);

    const bounds = L.latLngBounds(latLngs);
    map.fitBounds(bounds);
  }

  // Initialisierung der Karte mit Standardansicht
  initializeMap(): any {
    // Nur sicherstellen, dass dies im Browser ausgeführt wird (window ist verfügbar)
    if (typeof window === 'undefined') {
      return {}; // Rückgabe eines leeren Objekts, wenn auf dem Server
    }

    return import('leaflet').then((L) => {
      const map = L.default.map('map').setView([51.502, -0.142], 13);

      // Hinzufügen einer Karte von OpenStreetMap
      L.default.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
      }).addTo(map);

      return map;
    });
  }
}
