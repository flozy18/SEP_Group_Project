import {BenutzerService} from "./benutzer.service";
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { BenutzerRegistrierungComponent } from './benutzer.component';
import { AdminModule } from "../Admin Registrierung/admin.module";

@NgModule({
  declarations: [
    BenutzerRegistrierungComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    AdminModule,
  ],
  exports: [
    BenutzerRegistrierungComponent
  ],
  providers: [BenutzerService]
})
export class BenutzerModule { }
