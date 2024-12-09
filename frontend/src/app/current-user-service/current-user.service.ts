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
    this.http.get<CurrentUserInformationDTO>(`http://localhost:8080/user/information/${username}`).subscribe(data => {
      this.user = data;
      sessionStorage.setItem(CurrentUserService.USERID, String(this.user.userId));
      sessionStorage.setItem(CurrentUserService.USERNAME, username);
      sessionStorage.setItem(CurrentUserService.ROLE, String(this.user.role))
    });
  }

  public logout() {
    sessionStorage.removeItem(CurrentUserService.USERID);
    sessionStorage.removeItem(CurrentUserService.USERNAME);
    sessionStorage.removeItem(CurrentUserService.ROLE);
  }

  public getUserId(){
    return Number(sessionStorage.getItem(CurrentUserService.USERID));
  }

  public getUserName(){
    return sessionStorage.getItem(CurrentUserService.USERNAME);
  }

  public getUserRole() {
    if(sessionStorage.getItem(CurrentUserService.ROLE) === 'regular') {
      return Role.REGULAR;
    }
    else {
      return Role.ADMIN;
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
    return sessionStorage.getItem(CurrentUserService.ROLE) == 'regular';
  }

  public isUserAdmin() {
    return sessionStorage.getItem(CurrentUserService.ROLE) == 'admin';
  }
}
