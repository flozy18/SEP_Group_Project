import { Component, OnInit } from '@angular/core';
import { DatePipe, NgForOf, NgIf } from "@angular/common";
import { SelectGpxPointResponse } from "./select-gpx-point";
import { ActivatedRoute, Router } from "@angular/router";
import { HttpClient } from "@angular/common/http";

@Component({
  selector: 'app-select-gpx-point',
  standalone: true,
  imports: [
    NgIf,
    DatePipe,
    NgForOf
  ],
  templateUrl: './select-gpx-point.component.html',
  styleUrl: './select-gpx-point.component.scss'
})
export class SelectGpxPointComponent  implements OnInit {
  gpxPoints!: SelectGpxPointResponse[];
  activityName!: string;
  activityId!: number;
  url: string = 'http://localhost:8080/gpxPointPhoto'

  constructor(private router: Router, private activatedRoute: ActivatedRoute, private http: HttpClient) {}

  ngOnInit(): void {
    this.activatedRoute.params.subscribe((params) => {
      this.activityId = params['activityId'];
      this.activityName = params['activityName'];
      this.getGpxPoints();
    });
  }

  getGpxPoints() {
    this.http.get<SelectGpxPointResponse[]>(`${this.url}/activityTrack/${this.activityId}/gpxPoints`)
      .subscribe((data) => {
        this.gpxPoints = data;
      });
  }

  addPhoto(gpxPointId: number) {
    this.router.navigate([`/gpx-point-photo-upload/${gpxPointId}`]);
  }

  deletePhoto(gpxPointId: number) {
    this.http.delete(`${this.url}/${gpxPointId}/photo`).subscribe(
      (response) => {
        console.log('Das Foto wurde erfolgreich gelöscht', response);
        alert('Das Foto wurde erfolgreich gelöscht');
        this.getGpxPoints();
      },
      (err) => {
        console.error('Das Foto konnte nicht gelöscht werden', err);
        alert('Das Foto konnte nicht gelöscht werden');
      }
    )
  }

  deleteCaption(gpxPointId: number) {
    this.http.delete(`${this.url}/${gpxPointId}/photo/caption`).subscribe(
      (response) => {
        console.log('Die Caption wurde erfolgreich gelöscht', response);
        alert('Die Caption wurde erfolgreich gelöscht');
        this.getGpxPoints();
      },
      (err) => {
        console.error('Die Caption konnte nicht gelöscht werden', err);
        alert('Die Caption konnte nicht gelöscht werden');
      }
    )
  }
}
