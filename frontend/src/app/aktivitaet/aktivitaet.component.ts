import { Component } from '@angular/core';
import { AktivitaetService } from "./aktivitaet.service";
import { ActivityRequest, ApiResponse } from "./aktivitaet.interface";
import { Router } from "@angular/router";

@Component({
  selector: 'app-aktivitaet',
  templateUrl: './aktivität-hinzufügen.html',
  styleUrls: ['./aktivitaet-hinzufügen.css']
})

export class AktivitaetComponent {

  activity: ActivityRequest = {
    name: '',
    type: '',
    visibility: false,
    userId: null
  };

  constructor(private aktivitaetService: AktivitaetService, private router: Router) { }

  createActivity(): void {
    // userID aus dem SessionStorage abrufen
    const storedUserID = sessionStorage.getItem('userID');
    console.log("Aktueller User: ", storedUserID);

    if (storedUserID) {
      // userID als Zahl in die Aktivität einfügen
      this.activity.userId = Number(storedUserID);

      // Debug-Ausgabe der Aktivität
      console.log("Aktuelle Aktivität:", this.activity);

      // Sende Aktivität an den Service
      this.aktivitaetService.createActivity(this.activity).subscribe(
        (response: ApiResponse) => {
          console.log("Antwort der API:", response.message);
          console.log("Erstellte Aktivität ID:", response.activityId);

          // Weiterleitung zur GPX-Seite mit activityId
          this.router.navigate(['/GPX'], {
            state: { activityId: response.activityId }
          });
          sessionStorage.setItem('activityId', response.activityId);
        },
        (error) => {
          console.error("Fehler bei der Erstellung der Aktivität:", error.error.message);
        }
      );
    }
  }
}

