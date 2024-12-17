import { Component, OnInit } from '@angular/core';
import { Router } from "@angular/router";
import { BenutzerService } from './benutzer.service';
import { Gender, RegistrationRequest, Role, Status } from './benutzer.interface';

@Component({
  selector: 'app-benutzer-registrierung',
  templateUrl: './benutzer-registrierung.html',
  styleUrls: ['./benutzer-registrierung.css']
})

export class BenutzerRegistrierungComponent implements OnInit {
  user: RegistrationRequest = {
    username: '',
    email: '',
    password: '',
    role: Role.REGULAR,
    firstName: '',
    lastName: '',
    height: null,
    weight: null,
    gender: null,
    birthday: null,
    status: Status.OFFLINE
  };

  selectedFile: File | null = null;

  constructor(private benutzerService: BenutzerService, private router: Router) { }

  ngOnInit(): void { }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.selectedFile = input.files[0];
    }
  }

  setRole(role: Role): void {
    this.user.role = role;
    console.log("aktuelle Rolle" + this.user.role);
  }

  registerUser(): void {
    const formData = new FormData();
    console.log("JSON.stringify(this.user) " + JSON.stringify(this.user));
    formData.append('registrationRequest', new Blob([JSON.stringify(this.user)], { type: 'application/json' }));
    console.log(formData);

    if (this.selectedFile) {
      formData.append('profilePicture', this.selectedFile, this.selectedFile.name);
    }

    // API-Aufruf über den Service
    this.benutzerService.registerUser(formData).subscribe({
      next: (response) => {
        console.log("Antwort von der API: ", response);

        if (response.status === 'success') {
          alert(response.message);  // Anzeige der Erfolgsnachricht
          this.router.navigate(['/']);
        } else {
          console.error("Fehler bei der Registrierung: ", response.message);
          alert("Ein Fehler ist aufgetreten: " + response.message);
        }
      },
      error: (error) => {
        console.error("Registrierung fehlgeschlagen: ", error);
        alert("Ein Fehler ist aufgetreten. Bitte versuchen Sie es erneut.");
      }
    });
  }

  protected readonly Role = Role;

  isValidWeight(weight: number | null): boolean {
    return weight !== null && weight > 0; // Null-Check und positive Zahl prüfen
  }

  isValidHeight(height: number | null): boolean {
    return height !== null && height > 0; // Null-Check und positive Zahl prüfen
  }

  isValidEmail(email: string) {
    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailPattern.test(email);
  }
}
