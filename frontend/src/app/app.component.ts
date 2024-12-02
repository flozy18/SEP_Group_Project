import {Component} from '@angular/core';
import {BenutzerModule} from "./Benutzer Registrierung/benutzer.module";
import {AktivitaetModule} from "./aktivitaet/aktivitaet.module";
import {Router, RouterLink, RouterOutlet} from "@angular/router";
import {RouterModule} from "@angular/router";
import {CurrentUserService} from "./current-user-service/current-user.service";
import {FormsModule} from "@angular/forms";
import {CommonModule} from "@angular/common";
import {LoginService} from "./login-service/login.service";

@Component({
  selector: 'app-root',
  standalone: true,
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss'],
  imports: [
    RouterOutlet,
    RouterLink,
    BenutzerModule,
    AktivitaetModule,
    RouterOutlet,
    RouterModule,
    FormsModule,
    CommonModule
  ]
})

export class AppComponent {
  title = 'SEP Move';
  userID: string | null = null;
  testValue: string = '';

  constructor(private loginService: LoginService) {}

  ngOnInit() {
    this.userID = this.loginService.getUserID();
  }



}
