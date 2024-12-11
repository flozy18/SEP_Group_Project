import { Component, OnInit } from '@angular/core';
import { FormsModule } from "@angular/forms";
import { CurrentUserService } from "../current-user-service/current-user.service";
import { ActivatedRoute } from "@angular/router";
import { HttpClient } from "@angular/common/http";
import { NgIf } from "@angular/common";
import { Location } from '@angular/common';

@Component({
  selector: 'app-gpx-point-photo-upload',
  standalone: true,
  imports: [
    FormsModule,
    NgIf
  ],
  templateUrl: './gpx-point-photo-upload.component.html',
  styleUrl: './gpx-point-photo-upload.component.scss'
})
export class GpxPointPhotoUploadComponent implements OnInit {

  gpxPointId!: number;
  currentUserId!: number;
  photoFile!: File;
  photo!: string;
  caption!: string;
  photoUploadUrl: string = 'http://localhost:8080/gpxPointPhoto'

  constructor(private currentUserService: CurrentUserService,
              private location: Location,
              private activatedRoute: ActivatedRoute,
              private http: HttpClient) {}

  ngOnInit() {
    this.getIds();
  }

  getIds() {
    if(this.currentUserService.getUserId()) {
      this.currentUserId = <number> this.currentUserService.getUserId();
    }
    this.activatedRoute.paramMap.subscribe((params) => {
      this.gpxPointId = Number(params.get('gpxPointId'));
    });
  }

  onUpload(event: Event) {
    const input = event.target as HTMLInputElement;
    const reader = new FileReader();

    if (input.files && input.files.length > 0) {
      this.photoFile = input.files[0];
      reader.onload = () => {
        this.photo = reader.result as string;
      };
      reader.readAsDataURL(input.files[0]);
    }
  }

  uploadPhoto() {
    const captionInput = document.getElementById('caption') as HTMLInputElement;
    this.caption = captionInput?.value.trim();

    const formData = new FormData();
    formData.append('photo', this.photoFile);
    if(this.caption) {
      formData.append('caption', this.caption);
    }

    this.http.post(`${this.photoUploadUrl}/${this.gpxPointId}/photo`, formData).subscribe(
      (response) => {
        console.log('Upload erfolgreich', response);
        alert('Das Foto wurde erfolgreich hochgeladen');
        this.location.back();
      },
      (err) => {
        console.error('Upload fehlgeschlagen', err);
        alert('Das Foto konnte nicht hochgeladen werden');
      }
    );
  }
}
