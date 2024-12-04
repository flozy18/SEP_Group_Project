import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { LoginService } from './login.service';
import { LoginRequest } from './login-service.interface';
import {FormsModule} from "@angular/forms";

@Component({
  selector: 'app-login-service',
  templateUrl: './login-service.component.html',
  styleUrls: ['./login-service.component.scss'],
  standalone: true,
  imports: [FormsModule],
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
          // userID im SessionStorage speichern
          this.loginService.setSession(response.userID);
          console.log("aktueller User: ", response.userID)

          if (response.status === 'success'){
            alert(response.message);
            // Weiterleitung zur nächsten Seite
            this.router.navigate(['/verify-2fa']);
          } else {
            console.error("Fehler beim Login: ", response.message);
            alert("Ein Fehler ist aufgetreten: " + response.message);
          }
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

