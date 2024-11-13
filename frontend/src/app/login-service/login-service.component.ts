import {Component, OnInit} from '@angular/core';
import { Router } from '@angular/router'; // Importiere Router für die Navigation
import {LoginRequest} from "./login-service.interface";
import {LoginService} from "./login.service";


@Component({
  selector: 'app-login-service',
  templateUrl: './login-service.component.html',
  styleUrls: ['./login-service.component.scss']
})

export class LoginServiceComponent implements OnInit{
  user: LoginRequest = {
    username: '',
    password: '',
  };

  constructor(private loginService: LoginService, private router: Router) {
  } // Router im Konstruktor bereitstellen

  ngOnInit(): void { }


  loginUser(): void {
    if (this.user.username && this.user.password) {  // Prüfe, ob beide Felder vorhanden sind
      this.loginService.loginUser(this.user)
        .subscribe({
          next: (response: LoginRequest) => {
            console.log("Login erfolgreich", response)
            this.router.navigate(['/verify-2fa']);
          },
          error: (error) => {
            console.error("Login fehlgeschlagen", error)
            alert('Login fehlgeschlagen: ' + error.error);
          }
        });
    } else {
      alert("Bitte Benutzername und Passwort eingeben");
    }
  }

}

