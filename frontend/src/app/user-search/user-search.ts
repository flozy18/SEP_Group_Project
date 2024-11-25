import { Component, OnInit, ElementRef, ViewChild, Renderer2 } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NgOptimizedImage} from "@angular/common";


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

export interface User {
  id: number;
  profile_picture: string;
  username: string;
  mail: string;
  activitySummary?: ActivitySummary;
  activities?: Activity[];
}

@Component({
  selector: 'app-user-search',
  templateUrl: './user-search.html',
  standalone: true,
  imports: [CommonModule, NgOptimizedImage]
  //styleUrls: ['./benutzer-suche.css']
})

export class UserSearchComponent implements OnInit {
  // Benutzer- und Aktivitätsdaten
  users: User[] = [];
  filteredUsers: User[] = [];
  searchTerm: string = '';
  selectedUser: User | null = null;

  @ViewChild('searchInput', { static: true }) searchInput: ElementRef | undefined;
  @ViewChild('searchButton', { static: true }) searchButton: ElementRef | undefined;

  constructor(private renderer: Renderer2) { }

  ngOnInit(): void {
    // Hier kannst du deine Benutzerdaten dynamisch hinzufügen oder aus einer API abrufen
    // fetchUsers wird später durch deine API-Aufruf-Methode ersetzt

    // Event-Listener für den Klick auf den Suchbutton hinzufügen
    this.addSearchButtonEventListener();
  }

  // Event-Listener für den Klick auf den Suchbutton hinzufügen
  addSearchButtonEventListener(): void {
    if (this.searchButton) {
      // Wir fügen den 'click'-Event-Listener für den Suchbutton hinzu
      this.renderer.listen(this.searchButton.nativeElement, 'click', () => {
        this.searchTerm = this.searchInput?.nativeElement.value || ''; // Hole den Wert des Suchfeldes
        this.handleSearch(); // Die Filter-Methode aufrufen
      });
    }
  }

  // Methode zum Filtern der Benutzerliste
  handleSearch(): void {
    this.filteredUsers = this.users.filter(user =>
      user.username.toLowerCase().includes(this.searchTerm.toLowerCase())
    );
  }

  // Methode, um die Details eines Benutzers anzuzeigen
  showUserDetails(user: User): void {
    this.selectedUser = user;
  }

  // Methode, um die Benutzerdetails zurückzusetzen
  resetUserDetails(): void {
    this.selectedUser = null;
  }
}
