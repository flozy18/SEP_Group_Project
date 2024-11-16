import { Component, OnInit } from '@angular/core';
import { Router } from "@angular/router";
import { BenutzerService } from './benutzer.service';
import { Gender, RegistrationRequest, Role, Status } from './benutzer.interface';
import {error} from "@angular/compiler-cli/src/transformers/util";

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
    height: 0,
    weight: 0,
    gender: Gender.MALE,
    birthday: new Date(),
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
  }

  registerUser(): void {
    const formData = new FormData();
    formData.append('registrationRequest', new Blob([JSON.stringify(this.user)], { type: 'application/json' }));

    if (this.selectedFile) {
      formData.append('profilePicture', this.selectedFile, this.selectedFile.name);
    }

    try {
      // API-Aufruf über den Service
      this.benutzerService.registerUser(formData)
          this.router.navigate(['/login']);
    }
    catch (e) {
      alert("Ein Fehler ist aufgetreten")
      console.error(e)
    }
  }

  protected readonly Role = Role;
}
