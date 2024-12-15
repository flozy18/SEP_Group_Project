import { Routes } from '@angular/router';
import { BenutzerRegistrierungComponent } from "./Benutzer Registrierung/benutzer.component";
import { AktivitaetComponent } from './aktivitaet/aktivitaet.component';
import { LoginServiceComponent } from "./login-service/login-service.component";
import { ZweifaktorComponent } from "./zweifaktor-service/zweifaktor-service.component";
import { UserComponent } from "./user-profile/user-profile";
import { UploadGpxDataComponent } from "./upload-gpx-data/upload-gpx-data.component";
import { UserSearchComponent } from "./user-search/user-search";
import { ChatComponent } from "./chat/chat.component";
import { UserDetailsComponent } from "./user-details/user-details.component";
import {FriendListComponent} from "./Freundesliste/Freundesliste";
import {FriendRequestComponent} from "./Freundschaftsanfragen/Freundschaftsanfragen";

export const routes: Routes = [
  { path: 'login', component: LoginServiceComponent },
  { path: 'verify-2fa', component: ZweifaktorComponent },
  { path: 'registrierung', component: BenutzerRegistrierungComponent },
  { path: 'aktivitaet', component: AktivitaetComponent },
  { path: 'Benutzerprofil', component: UserComponent },
  { path: 'profil/:userId', component: UserComponent },
  { path: 'GPX/:activityId', component: UploadGpxDataComponent },
  { path: 'Suche', component: UserSearchComponent },
  { path: 'Chat', component: ChatComponent },
  { path: 'user-details/:userId', component: UserDetailsComponent },
  { path: 'Freundesliste', component: FriendListComponent },
  { path: 'Requests', component: FriendRequestComponent }

];
