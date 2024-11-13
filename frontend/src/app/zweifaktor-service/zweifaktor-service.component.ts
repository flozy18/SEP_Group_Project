import {Component, OnInit} from '@angular/core';
import { Router } from '@angular/router';
import { ZweifaktorService } from './zweifaktor.service';
import { TwoFactorRequest } from './zweifaktor-service.interface';
import {response} from "express";
import {error} from "@angular/compiler-cli/src/transformers/util";

@Component({
  selector: 'app-zweifaktor',
  templateUrl: './zweifaktor-service.component.html',
  styleUrls: ['./zweifaktor-service.component.scss']
})

export class ZweifaktorComponent implements OnInit {
  user: TwoFactorRequest= {
    username: '',           // Der Benutzername sollte beim Login gesetzt werden
    securityCode: '' ,
    supersecurityCode:''// Der vom Benutzer eingegebene Verifizierungscode
  };


  constructor(private router: Router, private zweifaktorService: ZweifaktorService) {}

  ngOnInit():void {
  }


  onSubmit(): void{
    this.zweifaktorService.onSubmit(this.user).subscribe({
      next: (response:TwoFactorRequest)=>{
        console.log("Erfolgreich",response)
        this.router.navigate(['/dashboard']);
      },
      error:(error)=>{
        console.log("Nope",error)
        alert('Nope' + error.error);
      }
    });

  }
}
