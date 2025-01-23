import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from "@angular/router";
import { ActivityMapResponse, GpxPointPhotoResponse, GpxPointResponse } from "./map-models";
import { HttpClient } from "@angular/common/http";

@Component({
  selector: 'app-map-viewer',
  templateUrl: './map.html',
  standalone: true,
  imports: [CommonModule, FormsModule],
  styleUrls: ['./map.scss']
})
export class MapViewerComponent implements OnInit {

  activityId!: number;
  activityMapData!: ActivityMapResponse;

  constructor(private activatedRoute: ActivatedRoute, private http: HttpClient) {}

  ngOnInit(): void {
    this.loadActivity();
  }

  // Funktion zum Abrufen der Aktivitätsdaten und Bilder basierend auf der ID
  async loadActivity() {
    // Holen des Pfades aus der URL
    // const path = window.location.pathname;
    // const parts = path.split('/'); // Teilt den Pfad nach "/" auf
    // const activityId = parts[parts.length - 1];

    this.activatedRoute.params.subscribe((params) => {
      this.activityId = params['activityId'];
    });

    console.log(this.activityId);  // Gibt die Aktivitäts-ID aus

    // Überprüfen, ob eine gültige Aktivitäts-ID vorhanden ist
    if (!this.activityId) {
      document.getElementById('error-message')!.textContent = 'Keine Aktivität ausgewählt!';
      const map = this.initializeMap(); // Standardkarte anzeigen
      return;
    }
    // Abrufen der Aktivitätsdaten basierend auf der ID
    this.fetchActivityData(this.activityId.toString())
      .then(async activityMapData => {
        if (!activityMapData) {
          throw new Error('Keine Daten empfangen');
        }

        // Umwandlung der Base64-Bilder (vorerst leer, weil sie später nachgeladen werden)
        // const photos = activityMapData.coordinates.map(() => '');

        const map = await this.initializeMap(); // Karte initialisieren
        this.showActivityOnMap(map, activityMapData.coordinates, activityMapData.photos); // Aktivität auf der Karte anzeigen

        // Fotos nachladen
        // this.updateMapWithPhotos(map, activityMapData.coordinates);

      })
      .catch(async error => {
        console.error('Fehler beim Laden der Aktivitätsdaten:', error);
        document.getElementById('error-message')!.textContent = 'Fehler beim Laden der Aktivitätsdaten. Bitte versuche es später erneut.';
        const map = await this.initializeMap(); // Standardkarte anzeigen bei Fehler
      });
  }

  // Funktion zum Abrufen der Aktivitätsdaten und der Map-Daten basierend auf der ID
  fetchActivityData(activityId: string): Promise<any> {
    return fetch(`http://localhost:8080/activity/map/${activityId}`)
      .then(response => response.json())
      .then(data => {
        // Hier werden die Aktivitätsdaten und Koordinaten kombiniert
        this.activityMapData = data;

        return {
          activityId: activityId,
          activityName: data.activityName,
          activityType: data.activityType,
          totalDuration: data.totalDuration,
          totalDistance: data.totalDistance,
          totalHeightGain: data.totalHeightGain,
          avgSpeed: data.avgSpeed,
          caloriesBurned: data.caloriesBurned,
          coordinates: data.coordinates,
          photos: data.photos,
          totalLikes: data.totalLikes
        };
      });
  }

  // Funktion zum Anzeigen der Aktivität auf der Karte
  async showActivityOnMap(map: any, coordinates: GpxPointResponse[], photos: GpxPointPhotoResponse[]): Promise<void> {
    // Dynamischer Import von Leaflet nur, wenn im Browser
    if (typeof window === 'undefined') {
      console.error('Leaflet ist nur im Browser verfügbar!');
      return;
    }

    const L = (await import('leaflet')).default; // Dynamischer Import von Leaflet

    const latLngs: L.LatLng[] = [];
    const markers: L.Marker[] = [];

    coordinates.forEach((coordinate: any, index: number) => {
      const latLng = L.latLng(coordinate.latitude, coordinate.longitude);
      latLngs.push(latLng);

      if(photos != null) {
        const photo = photos.find(p => p.gpxPointId == coordinate.gpxPointId)

        if(photo != null) {
          const marker = L.marker(latLng).addTo(map);
          let caption = photo.caption;

          if(caption == null) {
            caption = '';
          }

          const popupContent = `
        <div id="photo-content-${index}">
          <img id="photo-${index}" src="${photo.photo}" alt="Bild" style="width: 200px; height: auto;">
          <p>${caption}</p>
        </div>`;

          marker.bindPopup(popupContent);
          marker.setPopupContent(popupContent); // Aktualisiere den Popup-Inhalt mit dem Foto
          markers.push(marker);
        }
      }
    });

    const polyline = L.polyline(latLngs, { color: 'red', weight: 2, opacity: 0.7 }).addTo(map);

    const activityDetails = `
        <div id="activity-details">
          <p><strong>Aktivität:</strong> ${this.activityMapData.activityName}</p>
          <p><strong>Typ:</strong> ${this.activityMapData.activityType}</p>
          <p><strong>Gesamtdauer:</strong> ${this.activityMapData.totalDuration}</p>
          <p><strong>Gesamtdistanz:</strong> ${this.activityMapData.totalDistance}</p>
          <p><strong>Durchschnittsgeschwindigkeit:</strong> ${this.activityMapData.avgSpeed}</p>
          <p><strong>Höhenmeter:</strong> ${this.activityMapData.totalHeightGain}</p>
          <p><strong>Verbrannte Kalorien:</strong> ${this.activityMapData.caloriesBurned}</p>
          <p><strong>Likes:</strong> ${this.activityMapData.totalLikes}</p>
        </div>`;

    polyline.bindPopup(activityDetails);
    polyline.setPopupContent(activityDetails); // Aktualisiere den Popup-Inhalt mit dem Foto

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
