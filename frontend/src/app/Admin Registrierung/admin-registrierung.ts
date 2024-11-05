import { Component } from '@angular/core';
import { FrontendService } from '../frontend.service';
import {Role} from "../Benutzer Registrierung/benutzer.interface";
import {FormsModule} from "@angular/forms";

@Component({
  selector: 'app-admin-registrierung',
  templateUrl: './admin-registrierung.html',
  standalone: true,
  imports: [
    FormsModule
  ],
  styleUrls: ['./admin-registrierung.css']
})
export class AdminRegistrierungComponent {
  constructor(private frontendService: FrontendService) {}

  registerAdmin(adminDaten: any) {
    this.frontendService.postData(adminDaten).subscribe(
      response => {
        console.log('Admin registriert:', response);
      },
      error => {
        console.error('Fehler bei der Admin-Registrierung:', error);
      }
    );
  }

  protected readonly Role = Role;
}

