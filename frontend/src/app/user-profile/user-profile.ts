import { HttpClientModule } from '@angular/common/http';
import { HttpClient } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CurrentUserService } from "../current-user-service/current-user.service";
import { Router } from "@angular/router";
import { ActivatedRoute } from '@angular/router';

export enum ActivityType {
  CYCLING = 'CYCLING',
  WALKING = 'WALKING',
  HIKING = 'HIKING',
  RUNNING = 'RUNNING'
}

export enum ActivityVisibility {
  PUBLIC='PUBLIC',
  PRIVATE='PRIVATE',
  FRIENDS_ONLY='FRIENDS_ONLY'
}

export interface User {
  id: number | undefined;
  profile_picture: string | undefined;
  username: string | undefined;
  role: 'admin' | 'user';
  firstname: string | undefined;
  lastname: string | undefined;
  email: string | undefined;
  height?: number; // Neu hinzugefügt
  weight?: number; // Neu hinzugefügt
  gender?: string; // Neu hinzugefügt, z.B. 'Male' oder 'Female'
  birthday?: Date; // Neu hinzugefügt
  activitySummary?: ActivitySummary | undefined;
  activities?: Activity[];
  achievements?: Achievement[];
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

export interface Activity {
  id: number | undefined;
  name: string | undefined;
  visibility: keyof typeof ActivityVisibility;
  type: keyof typeof ActivityType; // Hier wird der Typ auf den Enumwert von ActivityType begrenzt
  date: Date | undefined;
  duration: number | undefined; // in Minuten
  distance: number | undefined; // in Metern
  averageSpeed: number | undefined; // in km/h
  elevation: number | undefined; // in Metern
  calories: number | undefined; // in kcal
  totalLikes: number | undefined;
}

export interface Achievement {
  activityType: keyof typeof ActivityType;
  achievementType: 'SINGLE' | 'TOTAL';
  requiredDistance: number;
  achieved: boolean;
}

export interface UserProfileResponse {
  userInfo: User;
  activitySummary: ActivitySummary;
  activityStatistics: Activity[];
  achievements: string[],
}

@Component({
  selector: 'app-user',
  templateUrl: './user-profile.html',
  standalone: true,
  imports: [CommonModule, HttpClientModule, FormsModule],
  styleUrls: ['./user-profile.scss'],
})
export class UserComponent implements OnInit {
  // Verwende readonly anstelle von const, um eine konstante Liste in der Klasse zu definieren
  readonly activityFields: (keyof Activity)[] = [
    'id',
    'name',
    'visibility',
    'type',
    'date',
    'duration',
    'distance',
    'averageSpeed',
    'elevation',
    'calories',
    'totalLikes',
  ];

  user: User = {
    id: undefined,
    profile_picture: undefined,
    username: undefined,
    role: 'user',
    firstname: undefined,
    lastname: undefined,
    email: undefined,
    activitySummary: undefined,
    activities: [],
    achievements: [], // Neu hinzugefügt
  };

  formattedAchievements: string[] = [];
  searchQuery: string = '';
  filteredActivities: Activity[] = [];
  private apiUrl = 'http://localhost:8080/user/profile';
  likes!: number;

  private isAscending = true;
  private sortColumn: number | null = null;

  constructor(
    private http: HttpClient,
    private currentUserService: CurrentUserService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    // Prüfe, ob eine userId in den Routenparametern vorhanden ist
    this.route.paramMap.subscribe(params => {
      const userIdFromRoute = params.get('userId');
      if (userIdFromRoute) {
        // Lade das Profil des Freundes (userId aus der Route)
        this.loadUserProfile(+userIdFromRoute);
      } else {
        // Andernfalls lade das eigene Profil
        this.getUserIdFromSessionStorage();
      }
    });
  }

  getTotalLikes(userId: number) {
    this.http.get<number>(`http://localhost:8080/socialFeed/user/${userId}/likes`).subscribe((data) => {
      this.likes = data;
    })
  }

  private getUserIdFromSessionStorage(): void {
    const storedUserID = this.currentUserService.getUserId();
    if (storedUserID) {
      const userIdParam = storedUserID; // Konvertiere zu einer Zahl
      this.loadUserProfile(userIdParam);
    } else {
      console.error('UserId ist nicht im SessionStorage vorhanden!');
    }
  }

  loadUserProfile(userId: number): void {
    this.getTotalLikes(userId);
    this.getUser(userId)
      .pipe(
        tap((data: any) => {
          if (data) {
            // Benutzerinformationen zuweisen
            this.user = {
              id: data.userInfo?.id || undefined,
              profile_picture: this.isValidBase64(data.userInfo?.profilePicture) ? data.userInfo?.profilePicture.trim() : null,
              username: data.userInfo?.username || '',
              role: data.userInfo?.role || 'user',
              firstname: data.userInfo?.firstName || '',
              lastname: data.userInfo?.lastName || '',
              email: data.userInfo?.email || '',
              height: data.userInfo?.height || undefined,
              weight: data.userInfo?.weight || undefined,
              gender: data.userInfo?.gender || undefined,
              birthday: data.userInfo?.birthday || undefined,
              activitySummary: data.activitySummary || undefined,
              activities: this.mapActivities(data.activityStatistics) || [], // Aktivitäten richtig mappen
              //activities: data.activityStatistics || [], // Mapping der Aktivitätenliste
              //activities: this.mapActivities(data.activityStatistics) || [], // Aktivitäten richtig mappen
              achievements: data.achievements
            };
            this.formattedAchievements = this.formatAchievements(data.achievements || []);
            console.log('Formatierte Achievements:', this.formattedAchievements);

            console.log('Zugewiesener Benutzer:', this.user);

            // Filtere Aktivitäten nur für Nicht-Admins
            this.filteredActivities = this.user.role === 'admin' ? [] : [...(this.user.activities || [])];
            console.log('Gefilterte Aktivitäten:', this.filteredActivities);
          } else {
            console.error('Keine Daten gefunden!');
            this.user = {
              id: undefined,
              profile_picture: undefined,
              username: '',
              role: 'user',
              firstname: '',
              lastname: '',
              email: '',
              height: undefined,
              weight: undefined,
              gender: undefined,
              birthday: undefined,
              activitySummary: undefined,
              activities: [],
              achievements: [] // Neu hinzugefügt
            };
            this.filteredActivities = [];
          }
        })
      )
      .subscribe({
        next: () => {
          console.log('Benutzerprofil erfolgreich geladen:', this.user);
        },
        error: (error) => {
          console.error('Fehler beim Laden des Benutzerprofils:', error);
          this.filteredActivities = [];
        }
      });
  }

// Funktion zum Mappen der Aktivitäten
  private mapActivities(activities: any[]): Activity[] {
    return activities.map(activity => ({
      id: activity.id,
      name: activity.activityName || '',
      visibility: activity.activityVisibility as keyof typeof ActivityVisibility,
      type: activity.activityType as keyof typeof ActivityType, // Hier wird der Typ auf den Enumwert von ActivityType begrenzt
      date: activity.activityDate || new Date(), // Falls kein Datum vorhanden ist, können Sie ein Standarddatum verwenden oder das Datum vom Backend übernehmen.
      duration: activity.totalDuration || 0,
      distance: activity.totalDistance || 0,
      averageSpeed: activity.avgSpeed || 0,
      elevation: activity.totalHeightGain || 0,
      calories: activity.caloriesBurned || 0,
      totalLikes: activity.totalLikes || 0,
    }));
  }

  private formatAchievements(achievements: Achievement[]): string[] {
    return achievements
      .filter((achievement) => achievement.achieved) // Nur erreichte Erfolge
      .map((achievement) => {
        const activity = this.translateActivityType(achievement.activityType);
        const type =
          achievement.achievementType === 'SINGLE'
            ? 'in einer einzigen Aktivität'
            : 'insgesamt';
        const distance = achievement.requiredDistance;

        return `${activity}: ${distance} km ${type} - erreicht`;
      });
  }

  // Funktion zur Übersetzung des Activity-Typs
  public translateActivityType(activityType: keyof typeof ActivityType): string {
    switch (activityType) {
      case ActivityType.CYCLING:
        return 'Radfahren';
      case ActivityType.HIKING:
        return 'Wandern';
      case ActivityType.WALKING:
        return 'Spazierengehen';
      case ActivityType.RUNNING:
        return 'Laufen';
      default:
        return "Unbekannter Typ";
    }
  }

  // Methode zur Überprüfung der Base64-Gültigkeit
  private isValidBase64(str: string | null): boolean {
    if (!str) return false;
    const regex = /^data:image\/(jpeg|png|gif);base64,/;
    return regex.test(str);
  }

  getUser(id: number): Observable<UserProfileResponse> {
    return this.http.get<UserProfileResponse>(`${this.apiUrl}/${id}`);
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

  editPhotos(activityName: string, activityId: number) {
    this.router.navigate([`/gpx-point-selection/${activityName}/${activityId}`])
  }

  showMap(activityId: number) {
    this.router.navigate([`/map/${activityId}`])
  }

  viewChart(activityId: any): void {
    this.router.navigate([`/diagramm/${activityId}`]);
  }

  searchActivity(search: string) {
    const searchTerm = search.trim().toLowerCase();

    this.filteredActivities = (this.user.activities || []).filter(activity => {
      return (
        activity.name?.toLowerCase().includes(searchTerm)
      );
    });
  }

  navigateToComments(activityId: number | undefined): void {
    console.log("ID:" + activityId);
    window.location.href = `/comments/${activityId}`;
  }
}
