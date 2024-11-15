import {Component, OnInit} from '@angular/core';
import {BenutzerService} from './benutzer.service';
import {Gender, RegistrationRequest, Role, Status} from './benutzer.interface';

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
    role: Role.REGULAR,
    firstName: '',
    lastName: '',
    height: 0,
    weight: 0,
    gender: Gender.MALE,
    birthday: new Date(),
    status: Status.OFFLINE
  };

  constructor(private benutzerService: BenutzerService) {}

  ngOnInit(): void {}

  setRole(role: Role): void {
    this.user.role = role;
  }

  // Flags für Erfolg oder Fehler
  registrationSuccess: boolean = false;
  registrationError: string | null = null;

  registerUser(): void {
    console.log('Aktuelle Rolle:', this.user.role);
    console.log("Formulardaten:", this.user);

    // API-Aufruf zur Registrierung
    this.benutzerService.registerUser(this.user).subscribe({
      next: (response) => {
        // Bei Erfolg
        console.log('Registrierung erfolgreich:', response);
        this.registrationSuccess = true;
        this.registrationError = null;
      },
      error: (err) => {
        // Bei Fehler
        console.error('Fehler bei der Registrierung:', err);
        this.registrationSuccess = false;
        this.registrationError = 'Fehler bei der Registrierung: ' + err.message;
      }
    });
  }

  protected readonly Role = Role;
}
