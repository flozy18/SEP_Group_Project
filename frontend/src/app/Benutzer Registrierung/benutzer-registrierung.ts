import { Component } from '@angular/core';
import { FrontendService } from '../frontend.service';

@Component({
  selector: 'app-benutzer-registrierung',
  templateUrl: './benutzer-registrierung.html',
  standalone: true,
  styleUrls: ['./benutzer-registrierung.css']
})
export class BenutzerRegistrierungComponent {
  constructor(private frontendService: FrontendService) {}

  registerUser(userDaten: any) {
    this.frontendService.postData(userDaten).subscribe(
      response => {
        console.log('Benutzer registriert:', response);
      },
      error => {
        console.error('Fehler bei der Benutzer-Registrierung:', error);
      }
    );
  }
}
