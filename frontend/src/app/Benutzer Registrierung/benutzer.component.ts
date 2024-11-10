
import { Component, OnInit } from '@angular/core';
import { BenutzerService } from './benutzer.service';
import { RegistrationRequest, Role, Gender} from './benutzer.interface';

@Component({
  selector: 'app-benutzer-registrierung',
  templateUrl: './benutzer-registrierung.html',
  styleUrls: ['./benutzer-registrierung.css']
})

export class BenutzerRegistrierungComponent implements OnInit {
  // Initialisiere das `user`-Objekt mit Standardwerten
  user: RegistrationRequest = {
    username: '',
    email: '',
    password: '',
    role: Role.REGULAR, // Standardmäßig als "Benutzer" gesetzt
    firstName: '',
    lastName: '',
    height: 0,
    weight: 0,
    gender: Gender.MALE, // Standardwert für das Geschlecht
    birthday: new Date()
  };

  constructor(private benutzerService: BenutzerService) {}

  ngOnInit(): void {}

  setRole(role: Role): void {
    this.user.role = role;
  }

  // Registrierungsmethode, die den Service aufruft
  registerUser(): void {
    // Überprüfe den Wert von user.role
    console.log('Aktuelle Rolle:', this.user.role); // Sollte entweder Role.REGULAR oder Role.ADMIN sein

    console.log("Formulardaten:", this.user)

    this.benutzerService.registerUser(this.user)
      .subscribe({
        next: response => console.log('Registrierung erfolgreich:', response),
        error: error => console.error('Registrierung fehlgeschlagen:', error)
      });
  }

  protected readonly Role = Role;
}
