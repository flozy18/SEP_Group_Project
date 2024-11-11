import { Routes } from '@angular/router';
import { BenutzerRegistrierungComponent} from "./Benutzer Registrierung/benutzer.component";
import { AktivitaetComponent } from './aktivitaet/aktivitaet.component';

export const routes: Routes = [
  { path: "benutzer-registrierung", component: BenutzerRegistrierungComponent },
  { path: "aktivitaet-hinzufuegen", component: AktivitaetComponent }
];


