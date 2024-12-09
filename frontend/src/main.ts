import { bootstrapApplication } from '@angular/platform-browser';
import { AppComponent } from "./app/app.component";
import { provideRouter } from '@angular/router';
import { routes } from "./app/app.routes";
import { importProvidersFrom } from '@angular/core';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { BenutzerService } from "./app/Benutzer Registrierung/benutzer.service";
import { LoginService } from "./app/login-service/login.service";
import { AktivitaetService } from "./app/aktivitaet/aktivitaet.service";
import { ZweifaktorService } from "./app/zweifaktor-service/zweifaktor.service";
import { CurrentUserService } from "./app/current-user-service/current-user.service";

bootstrapApplication(AppComponent, {
  providers: [
    provideRouter(routes),
    importProvidersFrom(HttpClientModule, FormsModule, ReactiveFormsModule),
    BenutzerService, LoginService, ZweifaktorService, AktivitaetService, CurrentUserService
  ]
}).catch(err => console.error(err));
