import { HttpClientModule } from '@angular/common/http';
import { HttpClient } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Observable, of } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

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

export interface User {
  id: number | undefined;
  profile_picture: string | undefined;
  username: string | undefined;
  role: 'admin' | 'user';
  firstname: string | undefined;
  lastname: string | undefined;
  mail: string | undefined;
  height?: number; // Neu hinzugefügt
  weight?: number; // Neu hinzugefügt
  gender?: string; // Neu hinzugefügt, z.B. 'Male' oder 'Female'
  birthday?: Date; // Neu hinzugefügt
  activitySummary?: ActivitySummary | undefined;
  activities?: Activity[];
}


@Component({
  selector: 'app-user',
  templateUrl: './user-profile.html',
  standalone: true,
  imports: [CommonModule, HttpClientModule, FormsModule],
})
export class UserComponent implements OnInit {
  // Verwende readonly anstelle von const, um eine konstante Liste in der Klasse zu definieren
  readonly activityFields: (keyof Activity)[] = [
    'id',
    'name',
    'type',
    'timestamp',
    'duration',
    'distance',
    'averageSpeed',
    'elevation',
    'calories',
  ];



  user: User = {
    id: undefined,
    profile_picture: undefined,
    username: undefined,
    role: 'user',
    firstname: undefined,
    lastname: undefined,
    mail: undefined,
    activitySummary: undefined,
    activities: [],
  };

  searchQuery: string = '';
  filteredActivities: Activity[] = [];
  private apiUrl = 'http://localhost:8080/user/profile';

  private isAscending = true;
  private sortColumn: number | null = null;

  constructor(private http: HttpClient, private route: ActivatedRoute) {
  }

  ngOnInit(): void {
    this.getUserIdFromSessionStorage();
  }

  private getUserIdFromSessionStorage(): void {
    const storedUserID = sessionStorage.getItem('userID');
    if (storedUserID) {
      const userIdParam = +storedUserID; // Konvertiere zu einer Zahl
      this.loadUserData(userIdParam);
    } else {
      console.error('UserId ist nicht im SessionStorage vorhanden!');
    }
  }

  loadUserData(userId: number): void {
    this.getUser(userId)
      .pipe(
        tap((data) => {
          this.user = data || {
            id: undefined,
            profile_picture: undefined,
            username: '',
            role: 'user',
            firstname: '',
            lastname: '',
            mail: '',
            height: undefined,
            weight: undefined,
            gender: undefined,
            birthday: undefined,
            activitySummary: undefined,
            activities: [],
          };

          if (this.user.role === 'admin') {
            this.user.activities = [];
            this.user.activitySummary = undefined;
          } else {
            this.filteredActivities = this.user.activities || [];
          }

          this.loadProfilePicture();
          console.log('User Daten geladen:', this.user);
        }),
        catchError((error) => {
          console.error('Fehler beim Laden der Benutzerdaten', error);
          return of(null);
        })
      )
      .subscribe();
  }


  getUser(id: number): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/${id}`);
  }

  // loadProfilePicture(): void {
  //   this.getProfilePicture(this.user.id!)
  //     .pipe(
  //       tap((imageBlob) => {
  //         // Erstelle ein Object-URL aus dem Blob
  //         const imageUrl = URL.createObjectURL(imageBlob);
  //         this.user.profile_picture = imageUrl; // Bild-URL in das User-Objekt setzen
  //       }),
  //       catchError((error) => {
  //         console.error('Fehler beim Laden des Profilbildes', error);
  //         return of(null);
  //       })
  //     )
  //     .subscribe();
  // }

  loadProfilePicture(): void {
    this.getProfilePicture(this.user.id!).pipe(
      tap((base64String) => {
        const imageUrl = 'data:image/jpeg;base64,' + base64String;
        this.user.profile_picture = imageUrl; // Bild-URL als Base64 setzen
      }),
      catchError((error) => {
        console.error('Fehler beim Laden des Profilbildes', error);
        return of(null);
      })
    ).subscribe();
  }


  // API-Anfrage, um das Profilbild als Blob zu bekommen
  getProfilePicture(userId: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/profile-picture/${userId}`, { responseType: 'blob' });
  }

  // Sortiert die Tabelle nach der angegebenen Spalte (columnIndex)
  sortTable(columnIndex: number): void {
    const activities = this.user.activities || [];
    let isAscending = true;

    // Wenn auf die gleiche Spalte erneut geklickt wird, Reihenfolge umkehren
    if (this.sortColumn === columnIndex) {
      isAscending = !this.isAscending;
    }

    // Wir greifen jetzt direkt auf die Felder der 'Activity' zu, indem wir 'this.activityFields' verwenden
    const fieldName = this.activityFields[columnIndex]; // Holt sich das entsprechende Feld für die Spalte

    // Die Daten nach der entsprechenden Spalte sortieren
    activities.sort((a, b) => {
      let valueA = a[fieldName]; // Zugriff auf das Feld der 'Activity'
      let valueB = b[fieldName]; // Zugriff auf das Feld der 'Activity'

      // Wenn einer der Werte undefined ist, behandeln wir das als kleinsten Wert (oder höchsten, je nach gewünschtem Verhalten)
      if (valueA === undefined) {
        return isAscending ? -1 : 1; // valueA kommt zuerst, wenn aufsteigend (isAscending), andernfalls valueB kommt zuerst
      }
      if (valueB === undefined) {
        return isAscending ? 1 : -1; // valueB kommt zuerst, wenn aufsteigend (isAscending), andernfalls valueA kommt zuerst
      }

      // Wenn die Werte keine Zahl sind, String-Vergleich durchführen
      if (typeof valueA === 'string' && typeof valueB === 'string') {
        valueA = valueA.toLowerCase();  // Jetzt stellen wir sicher, dass es sich um Strings handelt
        valueB = valueB.toLowerCase();  // Nun sind diese Variablen sicher vom Typ 'string'
        return isAscending ? valueA.localeCompare(valueB) : valueB.localeCompare(valueA);
      }

      // Wenn die Werte Zahlen sind, numerischen Vergleich durchführen
      if (typeof valueA === 'number' && typeof valueB === 'number') {
        return isAscending ? valueA - valueB : valueB - valueA;
      }

      // Wenn der Typ nicht sicher ist (z.B. es gibt gemischte Typen), konvertiere die Werte in Zahlen
      valueA = Number(valueA);
      valueB = Number(valueB);

      // Vergleich nach der Konvertierung in Zahlen
      return isAscending ? valueA - valueB : valueB - valueA;
    });

    // Reihenfolge umkehren für den nächsten Klick
    this.isAscending = isAscending;
    this.sortColumn = columnIndex;
    this.filteredActivities = activities; // Die sortierten Aktivitäten werden der Liste zugewiesen
  }


}
