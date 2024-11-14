import { HttpClient, withFetch } from "@angular/common/http";
import { HttpClientModule} from "@angular/common/http";
import { Observable, of} from "rxjs";
import { Component, OnInit } from "@angular/core";
import { ActivatedRoute} from "@angular/router";
import { catchError, tap} from 'rxjs/operators';
import { CommonModule} from "@angular/common";

export interface Activity {
  id: number | undefined;
  name: string | undefined;
  type: string | undefined;
  timestamp: Date | undefined;
  duration: number | undefined; // in Minuten
  distance: number | undefined; // in Metern
  averageSpeed: number | undefined; // in km/h
  elevation: number | undefined; // in Metern
  calories: number | undefined; // in kcal
}

export interface ActivitySummary {
  totalActivities: number | undefined;
  totalDuration: number | undefined; // in Stunden
  totalDistance: number | undefined; // in km
  totalCalories: number | undefined; // in kcal
  totalElevation: number | undefined; // in Metern
  averageSpeed: number | undefined; // in km/h
  maxAverageSpeed: number | undefined; // in km/h
}

export interface User{
  id: number | undefined;
  profile_picture: string | undefined;
  username: string | undefined;
  role: "admin" | "user";
  firstname: string | undefined;
  lastname: string | undefined;
  mail: string | undefined;
  activitySummary?: ActivitySummary | undefined; // Aktivitätszusammenfassung
  activities?: Activity[];
}

@Component({
  selector: 'app-user',
  templateUrl: './user-profile.html',
  standalone: true,
  //styleUrls: ['./user-profile.scss'],
  imports: [CommonModule, HttpClientModule]
})



export class UserComponent implements OnInit {
  user: User = { // Hier wird `user` mit einem leeren Benutzer initialisiert
    id: undefined,
    profile_picture: undefined,
    username: undefined,
    role: "user",
    firstname: undefined,
    lastname: undefined,
    mail: undefined,
    activitySummary: undefined,
    activities: []
  };
  //add url of db
  private apiUrl = 'http://localhost:8080/profile'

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
        this.user = data || { // Fallback für den Fall, dass die Daten nicht zurückgegeben werden
          id: undefined,
          profile_picture: undefined,
          username: '',
          role: 'user',
          firstname: '',
          lastname: '',
          mail: '',
          activitySummary: undefined,
          activities: []
        };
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
