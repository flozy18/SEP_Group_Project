import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';
import { AdminRegistrierungComponent } from './admin.component';
import {AdminService} from "./admin.service";
import {BenutzerModule} from "../Benutzer Registrierung/benutzer.module";

@NgModule({ declarations: [
        AdminRegistrierungComponent
    ],
    exports: [
        AdminRegistrierungComponent
    ], imports: [CommonModule,
        FormsModule,
        ReactiveFormsModule], providers: [AdminService, provideHttpClient(withInterceptorsFromDi())] })
export class AdminModule { }
