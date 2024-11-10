import {Component} from '@angular/core';
import {BenutzerModule} from "./Benutzer Registrierung/benutzer.module";

@Component({
  selector: 'app-root',
  standalone: true,
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss'],
  imports: [
    BenutzerModule
  ]
})

export class AppComponent {
  title = 'SEP Move';
}
