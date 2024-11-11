import { Component } from '@angular/core';
import { AktivitaetService } from "./aktivitaet.service";


@Component({
  selector: 'app-aktivitaet',
  templateUrl: './aktivität-hinzufügen.html',
  styleUrls: ['./aktivitaet-hinzufügen.css']
})
export class AktivitaetComponent {

  constructor(private aktivitaetService: AktivitaetService) { }

  // Weitere Logik für die Komponente kann hier hinzugefügt werden
}
