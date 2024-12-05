import { Component, OnInit } from '@angular/core';
import { AdminService } from "./admin.service";
import { RegistrationRequest, Role } from './admin.interface';

@Component({
  selector: 'app-admin-registrierung',
  templateUrl: './admin-registrierung.html',
  styleUrls: ['./admin-registrierung.css']
})

export class AdminRegistrierungComponent implements OnInit {
  admin!: RegistrationRequest

  constructor(private adminService: AdminService) {}

  ngOnInit(): void {}

  setRole(role: Role): void {
    this.admin.role = role;
  }

  // Registrierungsmethode, die den Service aufruft
  registerAdmin(): void {
    this.adminService.registerAdmin(this.admin)
      .subscribe({
        next: response => console.log('Registrierung erfolgreich:', response),
        error: error => console.error('Registrierung fehlgeschlagen:', error)
      });
  }

  protected readonly Role = Role;
}
