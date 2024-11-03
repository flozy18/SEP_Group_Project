import { Component } from '@angular/core';
import { FrontendService } from '../frontend.service';

@Component({
  selector: 'app-aktivität-hinzufügen',
  templateUrl: './aktivität-hinzufügen.html',
  standalone: true,
  styleUrls: ['./aktivität-hinzufügen.css']
})
export class AktivitätHinzufügen {
  constructor(private frontendService: FrontendService) {}

  submitAktivität() {
    const aktivitätDaten = {
      name: 'Neue Aktivität',
      beschreibung: 'Beschreibung der Aktivität',
    };

    this.frontendService.postData(aktivitätDaten).subscribe(
      response => {
        console.log('Aktivität hinzugefügt:', response);
      },
      error => {
        console.error('Fehler beim Hinzufügen der Aktivität:', error);
      }
    );
  }
}
