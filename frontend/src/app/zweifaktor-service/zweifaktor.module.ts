import { ZweifaktorService} from "./zweifaktor.service";
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ZweifaktorComponent} from "./zweifaktor-service.component";

@NgModule({
  declarations: [
    ZweifaktorComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,

  ],
  exports: [
    ZweifaktorComponent
  ],
  providers: [ZweifaktorService]
})
export class ZweifaktorModule { }
