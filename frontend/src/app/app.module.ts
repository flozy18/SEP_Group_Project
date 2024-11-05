import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import {routes} from "./app.routes";
import { AppComponent } from "./app.component";
import { RouterModule } from "@angular/router";
import { BenutzerModule } from './benutzer/benutzer.module';


@NgModule({
  declarations: [
    AppComponent,

  ],
  imports: [BrowserModule, BenutzerModule, RouterModule.forRoot(routes)],
  bootstrap: [AppComponent]
})

export class AppModule{}
