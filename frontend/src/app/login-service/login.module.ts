import { LoginService } from "./login.service";
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { LoginServiceComponent } from "./login-service.component";


@NgModule({
  declarations: [

  ],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    LoginServiceComponent,
  ],
  exports: [
    LoginServiceComponent
  ],
  providers: [LoginService]
})
export class LoginModule { }
