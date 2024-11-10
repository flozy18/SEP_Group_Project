import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { AdminRegistrierungComponent } from './admin.component';
import {AdminService} from "./admin.service";
import {BenutzerModule} from "../Benutzer Registrierung/benutzer.module";

@NgModule({
  declarations: [
    AdminRegistrierungComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    HttpClientModule,
  ],
  exports: [
    AdminRegistrierungComponent
  ],
  providers: [AdminService]
})
export class AdminModule { }
