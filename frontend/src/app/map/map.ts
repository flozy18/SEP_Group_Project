import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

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
      .then(activityMapData => {
        if (!activityMapData) {
          throw new Error('Keine Daten empfangen');
        }

        // Umwandlung der Base64-Bilder (vorerst leer, weil sie später nachgeladen werden)
        const photos = activityMapData.coordinates.map(() => '');

        const map = this.initializeMap(); // Karte initialisieren
        this.showActivityOnMap(map, activityMapData, activityMapData.coordinates, photos); // Aktivität auf der Karte anzeigen

        // Fotos nachladen
        this.loadPhotos(activityMapData.activityId, activityMapData.coordinates)
          .then(fetchedPhotos => {
            this.updateMapWithPhotos(map, fetchedPhotos, activityMapData.coordinates);
          })
          .catch(error => {
            console.error('Fehler beim Laden der Fotos:', error);
          });

      })
      .catch(error => {
        console.error('Fehler beim Laden der Aktivitätsdaten:', error);
        document.getElementById('error-message')!.textContent = 'Fehler beim Laden der Aktivitätsdaten. Bitte versuche es später erneut.';
        const map = this.initializeMap(); // Standardkarte anzeigen bei Fehler
      });
  }

  // Funktion zum Abrufen der Aktivitätsdaten und der Map-Daten basierend auf der ID
  fetchActivityData(activityId: string): Promise<any> {
    return fetch(`http://localhost:8080/activity/map?activityId=${activityId}`)
      .then(response => response.json())
      .then(data => {
        // Hier werden die Aktivitätsdaten und Koordinaten kombiniert
        return {
          activityId: activityId,
          activityName: data.activityName,
          activityType: data.activityType,
          totalDuration: data.totalDuration,
          totalDistance: data.totalDistance,
          totalHeightGain: data.totalHeightGain,
          avgSpeed: data.avgSpeed,
          caloriesBurned: data.caloriesBurned,
          coordinates: data.coordinates
        };
      });
  }

  // Funktion zum Abrufen der Fotos basierend auf den Koordinaten und der Aktivitäts-ID
  loadPhotos(activityId: string, coordinates: any[]): Promise<string[]> {
    // Hier wird für jedes Koordinatenobjekt das Bild nachgeladen
    const photoPromises = coordinates.map((coordinate: any) => {
      const photoIndex = coordinate.photoIndex;
      return fetch(`http://localhost:8080/activity/photos?activityId=${activityId}&photoIndex=${photoIndex}`)
        .then(response => response.json())
        .then(photoBase64 => `data:image/jpeg;base64,${photoBase64}`);
    });

    return Promise.all(photoPromises);
  }

  // Funktion zum Aktualisieren der Karte mit den nachgeladenen Fotos
  updateMapWithPhotos(map: any, photos: string[], coordinates: any[]): void {
    coordinates.forEach((coordinate: any, index: number) => {
      const marker = map.markers[index];
      const photoBase64 = photos[index]; // Hole das Base64-Bild

      const popupContent = `
        <div id="popup-content-${index}">
          <img id="popup-img-${index}" src="${photoBase64}" alt="Bild" style="width: 200px; height: auto;">
          <p><strong>Aktivität:</strong> ${coordinate.activityName}</p>
          <p><strong>Typ:</strong> ${coordinate.activityType}</p>
          <p><strong>Gesamtdauer:</strong> ${coordinate.totalDuration}</p>
          <p><strong>Gesamtdistanz:</strong> ${coordinate.totalDistance}</p>
          <p><strong>Durchschnittsgeschwindigkeit:</strong> ${coordinate.avgSpeed}</p>
          <p><strong>Höhenmeter:</strong> ${coordinate.totalHeightGain}</p>
          <p><strong>Verbrannte Kalorien:</strong> ${coordinate.caloriesBurned}</p>
        </div>
      `;
      marker.setPopupContent(popupContent); // Aktualisiere den Popup-Inhalt mit dem Foto
    });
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
      markers.push(marker);
    });

    const polyline = L.polyline(latLngs, { color: 'red', weight: 2, opacity: 0.7 }).addTo(map);

    const bounds = L.latLngBounds(latLngs);
    map.fitBounds(bounds);

    // Speichern der Marker im Map-Objekt
    map.markers = markers;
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
