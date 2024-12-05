import {Component} from '@angular/core';
import {BenutzerModule} from "./Benutzer Registrierung/benutzer.module";
import {AktivitaetModule} from "./aktivitaet/aktivitaet.module";
import {ActivatedRoute, Router, RouterLink, RouterOutlet} from "@angular/router";
import {RouterModule} from "@angular/router";
import {CurrentUserService} from "./current-user-service/current-user.service";
import {FormsModule} from "@angular/forms";
import {CommonModule} from "@angular/common";
import {ChatModule} from "./chat/chat.module";

@Component({
  selector: 'app-root',
  standalone: true,
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss'],
  imports: [
    BenutzerModule,
    AktivitaetModule,
    RouterOutlet,
    RouterModule,
    FormsModule,
    CommonModule,
    ChatModule
  ]
})

export class AppComponent {
  title = 'SEP Move';

  constructor(protected currentUser: CurrentUserService, private router: Router, private activatedRoute: ActivatedRoute) {
  }

  logout() {
    this.currentUser.logout();
    this.router.navigate(['/']);
  }
}
