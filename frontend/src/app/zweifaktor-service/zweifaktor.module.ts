import { ZweifaktorService} from "./zweifaktor.service";
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ZweifaktorComponent } from "./zweifaktor-service.component";

@NgModule({
  declarations: [
  ],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    ZweifaktorComponent,

  ],
  exports: [
    ZweifaktorComponent
  ],
  providers: [ZweifaktorService]
})
export class ZweifaktorModule { }
