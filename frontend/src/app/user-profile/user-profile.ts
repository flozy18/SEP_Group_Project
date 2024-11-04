import { HttpClient } from "@angular/common/http";
import { Observable, of} from "rxjs";
import { Component, OnInit } from "@angular/core";
import { ActivatedRoute} from "@angular/router";
import { catchError, tap} from 'rxjs/operators'

export interface Activity {
  id: number;
  name: string;
  type: string;
  date: Date;
  duration: number; // in Minuten
  distance: number; // in Metern
  averageSpeed: number; // in km/h
  elevation: number; // in Metern
  calories: number; // in kcal
}

export interface ActivitySummary {
  totalActivities: number;
  totalDuration: number; // in Stunden
  totalDistance: number; // in km
  totalCalories: number; // in kcal
  totalElevation: number; // in Metern
  averageSpeed: number; // in km/h
  maxAverageSpeed: number; // in km/h
}

export interface User{
  id: number;
  profile_picture: string;
  username: string;
  role: "admin" | "user";
  firstname: string;
  lastname: string;
  mail: string;
  activitySummary?: ActivitySummary; // Aktivitätszusammenfassung
  activities?: Activity[];
}

@Component({
  selector: 'app-user',
  templateUrl: './user-profile.html',
  styleUrls: ['./user-profile.scss']
})

export class UserComponent implements OnInit {
  user?: User;
    //add url of db
  private apiUrl = 'http://localhost:8080/user'

  constructor(private http: HttpClient, private route: ActivatedRoute) {}

  ngOnInit(): void {
    this.getUserIdFromRoute();
  }

  private getUserIdFromRoute(): void {
    const userId = this.route.snapshot.paramMap.get('id');
    if(userId){
      // "+" stellt sicher, dass ein number wert zurück gegebenw ird, und kein String
      const userIdParam = +userId;
      this.loadUserData(userIdParam);
    }
    else {
      console.error('UserId ist nicht definiert!');
    }
  }


  loadUserData(userId: number): void{
    this.getUser(userId).pipe(
      tap(data => {
        this.user = data;
        console.log('User Daten geladen: ', this.user);

        if(this.user.role === 'admin'){
          this.user.activities =[];
          this.user.activitySummary = undefined;
        }
      }),
      catchError(error => {
        console.error('Fehler beim laden der Benutzerdaten', error);
        return of(null);
      })
    ).subscribe();
  }

  getUser(id: number): Observable<User>{
    return this.http.get<User>(`${this.apiUrl}/${id}`);
  }

}
