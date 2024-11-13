import { Routes } from '@angular/router';
import { BenutzerRegistrierungComponent} from "./Benutzer Registrierung/benutzer.component";
import { AktivitaetComponent } from './aktivitaet/aktivitaet.component';
import { LoginServiceComponent} from "./login-service/login-service.component";
import { ZweifaktorComponent} from "./zweifaktor-service/zweifaktor-service.component";

export const routes: Routes = [
  { path: 'login', component: LoginServiceComponent },
  { path: 'verify-2fa', component: ZweifaktorComponent },
  { path: "registrierung", component: BenutzerRegistrierungComponent },
  { path: "aktivitaet", component: AktivitaetComponent }
];


