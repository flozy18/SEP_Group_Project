import {Component, OnInit} from '@angular/core';
import {BenutzerModule} from "./Benutzer Registrierung/benutzer.module";
import {AktivitaetModule} from "./aktivitaet/aktivitaet.module";
import {RouterOutlet} from "@angular/router";
import {AppModule} from "./app.module";
import {RouterModule} from "@angular/router";
import { LoginService} from "./login-service/login.service";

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

export class AppComponent implements OnInit{
  title = 'SEP Move';
  userID: string | null = null; // Deklarieren der userID-Eigenschaft


  constructor(private loginService: LoginService) {}

  ngOnInit(): void {
    // Aktuelle userID aus dem SessionStorage abrufen
    this.userID = this.loginService.getUserID();
  }
}
