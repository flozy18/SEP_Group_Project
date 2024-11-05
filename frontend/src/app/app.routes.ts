import { Routes } from '@angular/router';
import { UserComponent } from "./user-profile/user-profile";
import { UploadGpxDataComponent } from "./upload-gpx-data/upload-gpx-data.component";

export const routes: Routes = [
  {path: 'UploadGPX', component: UploadGpxDataComponent},
  {path: 'user/:id', component: UserComponent }

];
