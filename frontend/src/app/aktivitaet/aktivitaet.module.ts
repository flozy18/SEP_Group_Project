import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { AktivitaetService } from "./aktivitaet.service";
import { AktivitaetComponent } from "./aktivitaet.component";

@NgModule({
  declarations: [
    AktivitaetComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
  ],
  exports: [
    AktivitaetComponent
  ],
  providers: [AktivitaetService]
})
export class AktivitaetModule { }
