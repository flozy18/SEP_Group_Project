import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';

import {routes} from "./app.routes";
import { AppComponent } from "./app.component";
import { UploadGpxDataComponent } from "./upload-gpx-data/upload-gpx-data.component";
import { BottomComponent } from "./bottom/bottom.component";
import { HeaderComponent } from "./header/header.component";
import {RouterModule} from "@angular/router";
import { UserComponent } from "./user-profile/user-profile";

@NgModule({
  declarations: [
    AppComponent,
    UploadGpxDataComponent,
    BottomComponent,
    HeaderComponent,
    UserComponent

  ],
  imports: [BrowserModule, RouterModule.forRoot(routes)],
  bootstrap: [AppComponent]
})

export class AppModule{}
