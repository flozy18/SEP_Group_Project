import { Component, OnInit } from '@angular/core';
import { AdminService } from './admin.service';
import {RegistrationRequest, Role} from './admin.interface';

@Component({
  selector: 'app-benutzer-registrierung',
  templateUrl: './benutzer-registrierung.html',
  styleUrls: ['./benutzer-registrierung.css']
})

export class BenutzerRegistrierungComponent implements OnInit {
  user: RegistrationRequest

  constructor(private benutzerService: AdminService) {}

  ngOnInit(): void {}

  setRole(role: Role): void {
    this.user.role = role;
  }

  // Registrierungsmethode, die den Service aufruft
  registerAdmin(): void {
    this.benutzerService.registerUser(this.user)
      .subscribe({
        next: response => console.log('Registrierung erfolgreich:', response),
        error: error => console.error('Registrierung fehlgeschlagen:', error)
      });
  }

  protected readonly Role = Role;
}
