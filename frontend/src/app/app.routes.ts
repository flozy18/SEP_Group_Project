import { Routes } from '@angular/router';
import { BenutzerRegistrierungComponent } from "./Benutzer Registrierung/benutzer.component";
import { AktivitaetComponent } from './aktivitaet/aktivitaet.component';
import { LoginServiceComponent } from "./login-service/login-service.component";
import { ZweifaktorComponent } from "./zweifaktor-service/zweifaktor-service.component";
import { UserComponent } from "./user-profile/user-profile";
import { UploadGpxDataComponent } from "./upload-gpx-data/upload-gpx-data.component";
import { UserSearchComponent } from "./user-search/user-search";
import { UserDetailsComponent } from "./user-details/user-details.component";
import { GpxPointPhotoUploadComponent } from "./gpx-point-photo-upload/gpx-point-photo-upload.component";
import { SelectGpxPointComponent } from "./select-gpx-point/select-gpx-point.component";
import { MapViewerComponent } from "./map/map";
import { LeaderboardComponent } from "./leaderboard-component/leaderboard-component.component";
import { DiagrammComponentComponent } from "./diagramm-component/diagramm-component.component";
import { FriendListComponent } from "./Freundesliste/Freundesliste";
import { FriendRequestComponent } from "./Freundschaftsanfragen/Freundschaftsanfragen";
import {ChatComponent} from "./chat/chat.component";
import { PublicFriendListComponent} from "./Freundesliste-öffentlich/Freundesliste-öffentlich";
import { SocialFeedComponent } from "./SocialFeed/SocialFeed";
import { ActivityLogComponent } from "./grafischesAktivitätsprotokoll/grafischesAktivitätsprotokoll";
import {KommentareComponent} from "./kommentare/kommentare";

export const routes: Routes = [
  { path: 'login', component: LoginServiceComponent },
  { path: 'verify-2fa', component: ZweifaktorComponent },
  { path: 'registrierung', component: BenutzerRegistrierungComponent },
  { path: 'aktivitaet', component: AktivitaetComponent },
  { path: 'Benutzerprofil', component: UserComponent },
  { path: 'profil/:userId', component: UserComponent },
  { path: 'GPX/:activityId', component: UploadGpxDataComponent },
  { path: 'Suche', component: UserSearchComponent },
  { path: 'gpx-point-selection/:activityName/:activityId', component: SelectGpxPointComponent },
  { path: 'gpx-point-photo-upload/:gpxPointId', component: GpxPointPhotoUploadComponent },
  { path: 'map/:activityId', component: MapViewerComponent },
  { path: 'leaderboard', component: LeaderboardComponent },
  { path: 'diagramm/:activityId',component:DiagrammComponentComponent},
  { path: 'Chat', component: ChatComponent },
  { path: 'user-details/:userId', component: UserDetailsComponent },
  { path: 'Freundesliste', component: FriendListComponent },
  { path: 'Requests', component: FriendRequestComponent },
  { path: 'friendlist', component: FriendListComponent},
  { path: 'public-friendlist/:userId/:friendId/:friendName', component: PublicFriendListComponent},
  { path: 'socialFeed', component: SocialFeedComponent},
  { path: 'comments/:activityId/:socialFeedEntryId', component: KommentareComponent},
  { path: 'activity/:activityId/comments', component: KommentareComponent},
  { path: 'activityLog', component: ActivityLogComponent},

];
