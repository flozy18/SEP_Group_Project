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
  };


  constructor(private router: Router, private zweifaktorService: ZweifaktorService) {}

  ngOnInit():void {
  }


  onSubmit(): void{
    this.zweifaktorService.onSubmit(this.user).subscribe({
      next: (response: any)=>{
        if(response.status === 'success'){
          alert(response.message);
          this.router.navigate(['/aktivitaet']);
        } else {
          console.error("Fehler bei Verifikation: ", response.message);
          alert("Ein Fehler ist aufgetreten: " + response.message);
        }
      },
      error:(error)=>{
        console.error("Verifikation fehlgeschlagen ", error)
        alert('Verifikation fehlgeschlagen' + error.error);
      }
    });

  }
}
