import { Component, OnInit } from '@angular/core';
import { FormsModule } from "@angular/forms";
import { CommonModule } from "@angular/common";
import { ActivatedRoute, Router } from "@angular/router";
import { HttpClient } from "@angular/common/http";
import { CurrentUserService } from "../current-user-service/current-user.service";

@Component({
  selector: 'app-upload-gpx-data',
  templateUrl: './upload-gpx-data.component.html',
  standalone: true,
  imports: [CommonModule, FormsModule],
  styleUrls: ['./upload-gpx-data.component.scss']
})
export class UploadGpxDataComponent implements OnInit {
  activityId: string | null = null;
  gpxActivityTrack: File | null = null;

  constructor(private router: Router, private http: HttpClient, private activatedRoute: ActivatedRoute, private currentUserService: CurrentUserService) {}

  ngOnInit() {
    this.activatedRoute.paramMap.subscribe((params) => {
      this.activityId = params.get('activityId');
      console.log('Geladene activityId:', this.activityId);
    });
  }


  // Wenn eine Datei ausgewählt wird
  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;

    if (input.files && input.files.length > 0) {
      this.gpxActivityTrack = input.files[0];
      console.log('Selected file:', this.gpxActivityTrack);
    }
  }

  // Beim Absenden des Formulars
  onSubmit(event: Event) {
    event.preventDefault();

    if (this.gpxActivityTrack) {
      const formData = new FormData();

      // Die gpx-Datei zum FormData hinzufügen
      formData.append('gpxTrack', this.gpxActivityTrack);

      // Falls activityId vorhanden, ebenfalls zum FormData hinzufügen
      if (this.activityId) {
        formData.append('activityId', this.activityId);
      }

      // Lydie: Füge userId aus sessionStorage hinzu
      const storedUserID = this.currentUserService.getUserId()?.toString();
      if (storedUserID) {
        formData.append('userId', storedUserID);
      } else {
        console.error('Fehler: userID ist nicht im SessionStorage gespeichert.');
        return; // Abbrechen, falls userId fehlt
      }

      // Hier sendest du die FormData zusammen mit der gpx-Datei an das Backend
      this.http.post('http://localhost:8080/activity/uploadGpx', formData).subscribe({
        next: (response) => {
          console.log('Erfolgreich hochgeladen:', response);

          // Weiterleitung zur Benutzerprofil-Seite
          this.router.navigate(['/Benutzerprofil']);
        },
        error: (error) => {
          console.error('Fehler beim Hochladen:', error);
        }
      });
    } else {
      console.error('Es wurde keine Datei ausgewählt.');  // Fehlermeldung, wenn keine Datei ausgewählt wurde
    }
  }
}
