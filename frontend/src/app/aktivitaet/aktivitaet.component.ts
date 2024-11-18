import { Component } from '@angular/core';
import { AktivitaetService } from "./aktivitaet.service";
import { ActivityRequest, ActivityType } from "./aktivitaet.interface";


@Component({
  selector: 'app-aktivitaet',
  templateUrl: './aktivität-hinzufügen.html',
  styleUrls: ['./aktivitaet-hinzufügen.css']
})

export class AktivitaetComponent {

  activityId =

  activity: ActivityRequest = {
    activityName: '',
    activityType: ActivityType.CYCLING,
    visibility: false
  };

  constructor(private aktivitaetService: AktivitaetService) { }

  createActivity(): void{
    this.aktivitaetService.createActivity(this.activity)
  }
}
