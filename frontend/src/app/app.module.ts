import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';  // BrowserModule immer an erster Stelle
import { AppComponent } from './app.component';
import { RouterModule } from '@angular/router';
import { BenutzerModule} from "./Benutzer Registrierung/benutzer.module";
import { routes } from './app.routes';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { BenutzerRegistrierungComponent } from "./Benutzer Registrierung/benutzer.component";
import {BenutzerService} from "./Benutzer Registrierung/benutzer.service";


@NgModule({
  declarations: [
    AppComponent
  ],
  imports: [
    BrowserModule,
    BenutzerModule, // Stellt sicher, dass das Modul geladen wird
    RouterModule.forRoot(routes),  // Routen einbinden
    FormsModule,
    ReactiveFormsModule,
    AppComponent,
    HttpClientModule
  ],
  providers: [BenutzerService],
  bootstrap: [AppComponent]
})
export class AppModule { }

