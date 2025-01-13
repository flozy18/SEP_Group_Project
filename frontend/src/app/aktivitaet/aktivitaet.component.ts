import { Component } from '@angular/core';
import { AktivitaetService } from "./aktivitaet.service";
import { ActivityRequest, ApiResponse } from "./aktivitaet.interface";
import { Router } from "@angular/router";
import { CurrentUserService } from "../current-user-service/current-user.service";

@Component({
  selector: 'app-aktivitaet',
  templateUrl: './aktivität-hinzufügen.html',
  styleUrls: ['./aktivitaet-hinzufügen.css']
})
export class AktivitaetComponent {

  activity: ActivityRequest = {
    name: null,
    type: null,
    visibility: 'PRIVATE', // Standardwert auf PRIVATE setzen
    userId: null
  };

  constructor(private aktivitaetService: AktivitaetService, private router: Router, private currentUserService: CurrentUserService) { }

  createActivity(): void {
    // userID aus dem SessionStorage abrufen
    const storedUserID = this.currentUserService.getUserId();
    console.log("Aktueller User: ", storedUserID?.toString());

    if (storedUserID) {
      // userID in die Aktivität einfügen
      this.activity.userId = storedUserID;

      // Debug-Ausgabe der Aktivität
      console.log("Aktuelle Aktivität:", this.activity);

      // Sende Aktivität an den Service
      this.aktivitaetService.createActivity(this.activity).subscribe(
        (response: ApiResponse) => {
          console.log("Antwort der API:", response.message);
          console.log("Erstellte Aktivität ID:", response.activityId);

          // Weiterleitung zur GPX-Seite mit activityId
          this.router.navigate([`/GPX/${response.activityId}`]);
        },
        (error) => {
          console.error("Fehler bei der Erstellung der Aktivität:", error.error.message);
        }
      );
    }
  }
}
