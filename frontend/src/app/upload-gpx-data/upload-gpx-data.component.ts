import {Component} from '@angular/core';
import {FormsModule} from "@angular/forms";

@Component({
  selector: 'app-upload-gpx-data',
  templateUrl: './upload-gpx-data.component.html',
  styleUrls: ['./upload-gpx-data.component.scss']
})
export class UploadGpxDataComponent {

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;

    if (input.files && input.files.length > 0) {
      const file = input.files[0];
      console.log('Selected file:', file.name);
    }
  }

  onSubmit(event: Event) {
    event.preventDefault();

    const formData = new FormData((event.target as HTMLFormElement));

  }



}
