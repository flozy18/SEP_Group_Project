import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { LoginService } from './login.service';
import { LoginRequest } from './login-service.interface';

@Component({
  selector: 'app-login-service',
  templateUrl: './login-service.component.html',
  styleUrls: ['./login-service.component.scss']
})
export class LoginServiceComponent {
  user: LoginRequest = {
    username: '',
    password: '',
  };

  constructor(private loginService: LoginService, private router: Router) {}

  loginUser(): void {
    if (this.user.username && this.user.password) {
      this.loginService.loginUser(this.user).subscribe({
        next: (response) => {
          // userID und activityID im SessionStorage speichern
          this.loginService.setSession(response.userID, response.activityID);

          // Weiterleitung zur nächsten Seite
          this.router.navigate(['/verify-2fa']);
        },
        error: (error) => {
          console.error("Login fehlgeschlagen", error);
          alert('Login fehlgeschlagen: ' + error.error);
        }
      });
    } else {
      alert("Bitte Benutzername und Passwort eingeben");
    }
  }
}

