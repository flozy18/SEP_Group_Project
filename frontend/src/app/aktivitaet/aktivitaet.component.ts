import { Component } from '@angular/core';
import { AktivitaetService } from "./aktivitaet.service";
import { ActivityRequest, ActivityType } from "./aktivitaet.interface";
import {Router} from "@angular/router";


@Component({
  selector: 'app-aktivitaet',
  templateUrl: './aktivität-hinzufügen.html',
  styleUrls: ['./aktivitaet-hinzufügen.css']
})

export class AktivitaetComponent {


  activity: ActivityRequest = {
    activityName: null,
    activityType: null,
    visibility: null,
    userID: null
  };

  constructor(private aktivitaetService: AktivitaetService, private router: Router) { }

  createActivity(): void{
    // userID aus dem SessionStorage abrufen
    const storedUserID = sessionStorage.getItem('userID');
    console.log("Aktueller User: ", storedUserID)

    if(storedUserID) {
      // userID als Zahl in die Aktivität einfügen
      this.activity.userID = Number(storedUserID);
      this.aktivitaetService.createActivity(this.activity).subscribe(
        (activityId: number)=> {
          this.router.navigate(["/GPX"]), {
            state: {activityId}
          }
        }
      )
    }

  }
}
