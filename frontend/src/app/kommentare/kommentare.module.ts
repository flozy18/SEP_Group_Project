import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule} from "@angular/forms";
import {KommentareComponent} from "./kommentare";


@NgModule({
  declarations: [
    KommentareComponent
  ],
  imports: [
    CommonModule,
    FormsModule
  ],
  exports: [
    KommentareComponent
  ],
  providers: [

  ]
})
export class KommentareModule { }

