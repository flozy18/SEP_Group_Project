import {Component} from '@angular/core';
import {BenutzerModule} from "./Benutzer Registrierung/benutzer.module";
import {AktivitaetModule} from "./aktivitaet/aktivitaet.module";
import {Router, RouterLink, RouterOutlet} from "@angular/router";
import {RouterModule} from "@angular/router";
import {CurrentUserService} from "./current-user-service/current-user.service";
import {FormsModule} from "@angular/forms";
import {CommonModule} from "@angular/common";
import {HttpClient} from "@angular/common/http";
import {ChatModule} from "./chat/chat.module";
import {KommentareModule} from "./kommentare/kommentare.module";
//import { MapViewerComponent } from "./map/map";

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
    CommonModule,
    ChatModule,
    KommentareModule
  ]
})

export class AppComponent {
  title = 'SEP Move';
  url = 'http://localhost:8080/user/logout'

  constructor(protected currentUserService: CurrentUserService, private router: Router, private http: HttpClient) {
  }

  logout() {
    this.http.post(this.url + `/${this.currentUserService.getUserId()}`, {}).subscribe(
      () => {
        alert("Logout successful");
      },
      (error) => {
        console.error("Error during logout", error);
      }
    );

    this.currentUserService.logout();
    this.router.navigate(['/']);
  }

  isStartPage() {
    return this.router.url === '/';
  }
}
