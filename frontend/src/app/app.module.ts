import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { RouterModule } from '@angular/router';
import { BenutzerModule } from './Benutzer Registrierung/benutzer.module';
import { routes } from './app.routes';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { BenutzerService } from './Benutzer Registrierung/benutzer.service';
import { AktivitaetModule } from './aktivitaet/aktivitaet.module';
import { AktivitaetService } from './aktivitaet/aktivitaet.service';
import { LoginModule } from "./login-service/login.module";
import { LoginService } from "./login-service/login.service";
import { ZweifaktorService } from "./zweifaktor-service/zweifaktor.service";
import { ZweifaktorModule } from "./zweifaktor-service/zweifaktor.module";
import { ChatService } from "./chat/chat.service";
import { ChatModule } from "./chat/chat.module";
import { CurrentUserService } from "./current-user-service/current-user.service";
import { MapViewerComponent } from "./map/map";
import { LeaderboardComponent } from "./leaderboard-component/leaderboard-component.component";
import { LeaderboardService } from "./leaderboard-component/LeaderboardService";
import { DiagrammComponentComponent } from "./diagramm-component/diagramm-component.component";
import { SocialFeedComponent } from "./SocialFeed/SocialFeed";
import { CommonModule } from '@angular/common';
import {KommentareModule} from "./kommentare/kommentare.module";
import {KommentarService} from "./kommentare/kommentare.service";
import {KommentareComponent} from "./kommentare/kommentare";  // CommonModule importieren
import { ActivityLogComponent } from "./grafischesAktivitätsprotokoll/grafischesAktivitätsprotokoll";

@NgModule({
  declarations: [
  ],
  imports: [
    BrowserModule,
    BenutzerModule,
    AktivitaetModule,// Stellt sicher, dass das Modul geladen wird
    RouterModule.forRoot(routes, {useHash: true}),  // Routen einbinden
    FormsModule,
    ReactiveFormsModule,
    HttpClientModule,
    LoginModule,
    ZweifaktorModule,
    MapViewerComponent,
    LeaderboardComponent,
    DiagrammComponentComponent,
    ChatModule,
    SocialFeedComponent,
    CommonModule,
    ActivityLogComponent,
    KommentareModule
  ],
  providers: [BenutzerService, AktivitaetService, LoginService, ZweifaktorService, CurrentUserService, LeaderboardService, ChatService, KommentarService],
  exports: [
  ],
  bootstrap: []
})
export class AppModule { }

