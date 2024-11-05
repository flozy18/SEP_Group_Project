
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { BenutzerRegistrierungComponent } from './benutzer.component';

@NgModule({
  declarations: [
    BenutzerRegistrierungComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    HttpClientModule
  ],
  exports: [
    BenutzerRegistrierungComponent
  ]
})
export class BenutzerModule { }
