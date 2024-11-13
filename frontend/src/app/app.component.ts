import {Component} from '@angular/core';
import {BenutzerModule} from "./Benutzer Registrierung/benutzer.module";
import {AktivitaetModule} from "./aktivitaet/aktivitaet.module";
import {RouterOutlet} from "@angular/router";
import {AppModule} from "./app.module";
import {RouterModule} from "@angular/router";

@Component({
  selector: 'app-root',
  standalone: true,
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss'],
  imports: [
    BenutzerModule,
    AktivitaetModule,
    RouterOutlet,
    RouterModule
  ]
})

export class AppComponent {
  title = 'SEP Move';
}
