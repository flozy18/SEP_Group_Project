import {Component} from '@angular/core';
import {BenutzerModule} from "./Benutzer Registrierung/benutzer.module";
import {AktivitaetModule} from "./aktivitaet/aktivitaet.module";
import {ActivatedRoute, Router, RouterLink, RouterOutlet} from "@angular/router";
import {RouterModule} from "@angular/router";
import {CurrentUserService} from "./current-user-service/current-user.service";
import {FormsModule} from "@angular/forms";
import {CommonModule} from "@angular/common";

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

  constructor(protected currentUser: CurrentUserService, private router: Router, private activatedRoute: ActivatedRoute) {
  }

  logout() {
    this.currentUser.logout();
    this.router.navigate(['/']);
  }

  // isStartPage() {
  //   let isRoot = false;
  //
  //   this.activatedRoute.url.subscribe(urlSegments => {
  //     isRoot = urlSegments.length === 0;
  //   });
  //
  //   return isRoot;
  // }
}
