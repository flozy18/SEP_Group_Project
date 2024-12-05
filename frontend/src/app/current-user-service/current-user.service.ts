import { Injectable } from '@angular/core';
import { Role } from "../Admin Registrierung/admin.interface";
import { HttpClient } from "@angular/common/http";
import { CurrentUserInformationDTO } from "./current-user-information.interface";

@Injectable({
  providedIn: 'root'
})

export class CurrentUserService {
  public static readonly USERID = 'userid';
  public static readonly USERNAME = 'username';
  public static readonly ROLE = 'role';

  user!: CurrentUserInformationDTO;

  constructor(private http: HttpClient) {}

  public loginUser(username: string){
    try {
      this.http.get<CurrentUserInformationDTO>(`http://localhost:8080/user/information/${username}`).subscribe(data => {
        this.user = data;
        sessionStorage.setItem(CurrentUserService.USERID, String(this.user.userId));
        sessionStorage.setItem(CurrentUserService.USERNAME, username);
        sessionStorage.setItem(CurrentUserService.ROLE, String(this.user.role))
      });
    }
    catch(error) {
      return;
    }
  }

  public logout() {
    try {
      sessionStorage.removeItem(CurrentUserService.USERID);
      sessionStorage.removeItem(CurrentUserService.USERNAME);
      sessionStorage.removeItem(CurrentUserService.ROLE);
    }
    catch(error) {
      return;
    }
  }

  public getUserId(){
    try {
      return Number(sessionStorage.getItem(CurrentUserService.USERID));
    }
    catch(error) {
      return;
    }
  }

  public getUserName(){
    try {
      return sessionStorage.getItem(CurrentUserService.USERNAME);
    }
    catch(error) {
      return;
    }
  }

  public getUserRole() {
    try {
      if(sessionStorage.getItem(CurrentUserService.ROLE) === 'regular') {
        return Role.REGULAR;
      }
      else {
        return Role.ADMIN;
      }
    }
    catch(error) {
      return;
    }
  }

  public isLoggedIn() {
    try {
      return sessionStorage.getItem(CurrentUserService.USERID) !== null;
    }
    catch(error) {
      return;
    }
  }

  public isUserRegular() {
    try {
      return sessionStorage.getItem(CurrentUserService.ROLE) == 'regular';
    }
    catch(error) {
      return;
    }
  }

  public isUserAdmin() {
    try {
      return sessionStorage.getItem(CurrentUserService.ROLE) == 'admin';
    }
    catch(error) {
      return;
    }
  }
}
