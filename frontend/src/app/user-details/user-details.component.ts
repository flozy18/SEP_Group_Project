import { HttpClientModule } from '@angular/common/http';
import { HttpClient } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CurrentUserService } from "../current-user-service/current-user.service";
import { ActivatedRoute, Router } from "@angular/router";
import { Activity, ActivityType, ActivityVisibility, User } from "./user-details";

@Component({
  selector: 'app-user-details',
  templateUrl: './user-details.component.html',
  standalone: true,
  imports: [CommonModule, HttpClientModule, FormsModule],
  styleUrls: ['./user-details.component.scss'],
})
export class UserDetailsComponent implements OnInit {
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
    'totalLikes'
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
  };

  searchQuery: string = '';
  filteredActivities: Activity[] = [];
  private apiUrl = 'http://localhost:8080/user/profile';

  private isAscending = true;
  private sortColumn: number | null = null;

  userId!: number | undefined;
  currentUserId: number | undefined = undefined;
  likes!: number;

  constructor(private http: HttpClient, private currentUserService: CurrentUserService, private router: Router, private activatedRoute:ActivatedRoute) {
  }

  ngOnInit(): void {
    this.currentUserId = this.currentUserService.getUserId();
    this.getUserIdFromRoute();
  }

  navigateToComments(activityId: number | undefined): void {
    console.log("ID:" + activityId);
    window.location.href = `/comments/${activityId}`;
  }

  private getUserIdFromRoute(): void {
    this.activatedRoute.params.subscribe((params) => {
      this.userId = +params['userId'];
      this.loadUserProfile();
    });
  }

  loadUserProfile(): void {
    if(this.userId) {
      this.getUser(Number(this.userId))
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
              };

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
              };
              this.filteredActivities = [];
            }
          })
        )
        .subscribe({
          next: () => {
            this.getTotalLikes();
            console.log('Benutzerprofil erfolgreich geladen:', this.user);
          },
          error: (error) => {
            console.error('Fehler beim Laden des Benutzerprofils:', error);
            this.filteredActivities = [];
          }
        });
    }
  }

// Funktion zum Mappen der Aktivitäten
  private mapActivities(activities: any[]): Activity[] {
    return activities.map(activity => ({
      id: activity.id,  // Da keine ID in den Daten enthalten ist, können wir es als undefined setzen oder eine generieren.
      name: activity.activityName || '',
      visibility: activity.activityVisibility as keyof typeof ActivityVisibility,
      type: activity.activityType as keyof typeof ActivityType, // Hier wird der Typ auf den Enumwert von ActivityType begrenzt
      timestamp: new Date(), // Falls kein Datum vorhanden ist, können Sie ein Standarddatum verwenden oder das Datum vom Backend übernehmen.
      duration: activity.totalDuration || 0,
      distance: activity.totalDistance || 0,
      averageSpeed: activity.avgSpeed || 0,
      elevation: activity.totalHeightGain || 0,
      calories: activity.caloriesBurned || 0,
      totalLikes: activity.totalLikes || 0
    }));
  }

  // Funktion zur Übersetzung des Activity-Typs
  public translateActivityType(activityType: keyof typeof ActivityType): string {
    switch (activityType) {
      case 'CYCLING':
        return 'Radfahren';
      case 'WALKING':
        return 'Wandern';
      case 'HIKING':
        return 'Spazierengehen';
      case 'RUNNING':
        return 'Laufen';
      default:
        return activityType;
    }
  }

  // Methode zur Überprüfung der Base64-Gültigkeit
  private isValidBase64(str: string | null): boolean {
    if (!str) return false;
    const regex = /^data:image\/(jpeg|png|gif);base64,/;
    return regex.test(str);
  }

  getUser(id: number): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/${id}/currentUser/${this.currentUserId}`);
  }

  getTotalLikes() {
    this.http.get<number>(`http://localhost:8080/socialFeed/user/${this.userId}/likes`).subscribe((data) => {
      this.likes = data;
    })
  }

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

  backToSearch() {
    this.router.navigate(['/Suche'])
  }

  toFriendList() {
    if(this.userId == this.currentUserId) {
      this.router.navigate([`/friendlist`])
    }
    else {
      this.router.navigate([`/public-friendlist/${this.currentUserId}/${this.userId}/${this.user.username}`])
    }
  }
}

