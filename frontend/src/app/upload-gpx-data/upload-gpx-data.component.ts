import {Component, OnInit} from '@angular/core';
import {FormsModule} from "@angular/forms";
import { CommonModule} from "@angular/common";
import { Router, ActivatedRoute } from "@angular/router";
import { HttpClient } from "@angular/common/http";

@Component({
  selector: 'app-upload-gpx-data',
  templateUrl: './upload-gpx-data.component.html',
  standalone: true,
  imports:[CommonModule, FormsModule],
  styleUrls: ['./upload-gpx-data.component.scss']
})
//ActivitytrackRequest
export class UploadGpxDataComponent implements OnInit{
  dataId : string | null = null;

  constructor(private router: Router, private http: HttpClient) {
  }

  ngOnInit() {
    const navigation = this.router.getCurrentNavigation();
    if (navigation && navigation.extras.state) {
      this.dataId = navigation.extras.state['dataId'] || null;  // Fall-ID extrahieren, ansonsten null setzen
    }
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;

    if (input.files && input.files.length > 0) {
      const file = input.files[0];
      console.log('Selected file:', file.name);
    }
  }

  onSubmit(event: Event) {
    event.preventDefault();

    // Zunächst das FormData-Objekt erstellen und das Formular hinzufügen
    const formData = new FormData(event.target as HTMLFormElement);

    // Die dataId zum FormData hinzufügen
    if (this.dataId) {
      formData.append('dataId', this.dataId);
    }

    // Hier sendest du die FormData zusammen mit der dataId an das Backend
    this.http.post('http://localhost:8080/uploadGpx', formData).subscribe({
      next: (response) => {
        console.log('Erfolgreich hochgeladen:', response);
      },
      error: (error) => {
        console.error('Fehler beim Hochladen:', error);
      }
    });
  }


}
