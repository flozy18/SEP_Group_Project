import { Component, OnInit, ElementRef, ViewChild, ViewChildren, Renderer2 } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NgOptimizedImage } from "@angular/common";
import { HttpClient } from '@angular/common/http';
import { FormsModule } from "@angular/forms";
import {Router, RouterLink} from "@angular/router";
import { CurrentUserService } from "../current-user-service/current-user.service";
import { HttpErrorResponse } from '@angular/common/http';


export interface UserProfileSimpleResponse {
  id: number;
  username: string;
}

export interface Activity {
  id: number;
  name: string;
  type: string;
  date: Date;
  duration: number;
  distance: number;
  averageSpeed: number;
  elevation: number;
  calories: number;
}

export interface ActivitySummary {
  totalActivities: number;
  totalDuration: number;
  totalDistance: number;
  totalCalories: number;
  totalElevation: number;
  averageSpeed: number;
  maxAverageSpeed: number;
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
  selector: 'app-friend-list',
  templateUrl: './Freundesliste.html',
  standalone: true,
  imports: [CommonModule, NgOptimizedImage, FormsModule, RouterLink],
  styleUrls: ['./Freundesliste.css'],
})
export class FriendListComponent implements OnInit {
  listURL = 'http://localhost:8080/user/profile/search';
  sendRequestUrl = 'http://localhost:8080/friends/send-request';
  myFriendListUrl = 'http://localhost:8080/friends/getFriendList';
  changeListStatusUrl = 'http://localhost:8080/user/friend/listchange';
  deleteFriendUrl = 'http://localhost:8080/friends/delete-friend';
  searchTerm = '';
  liste: UserProfileSimpleResponse[] = [];
  freundesListe: any | undefined = undefined;
  user: User | null = null;
  userId: any = null;
  friendListStatus: boolean = false;  // Toggle-Status (Privat = false, Öffentlich = true)

  @ViewChild('searchInput', { static: true }) searchInput: ElementRef | undefined;
  @ViewChild('searchButton', { static: true }) searchButton: ElementRef | undefined;
  @ViewChildren('listItem') listItems: any;

  constructor(
    private renderer: Renderer2,
    private http: HttpClient,
    private router: Router,
    private currentUserService: CurrentUserService
  ) {}

  ngOnInit(): void {
    this.userId = this.currentUserService.getUserId();
    this.loadUserProfile(); // Stellt sicher, dass der Benutzer geladen ist
    this.addSearchButtonEventListener();
    this.addUserListEventListener();
    this.listFriends(); // lädt die Freundesliste
    this.loadFriendListStatus();
  }

  loadUserProfile(): void {
    // Holt das Benutzerprofil basierend auf der Benutzer-ID
    this.http.get<User>(`http://localhost:8080/user/profile/${this.userId}`).subscribe(
      (data) => {
        this.user = data;  // Setzt das Benutzerobjekt
      },
      (error) => {
        console.error('Error loading user profile:', error);
      }
    );
  }

  addSearchButtonEventListener(): void {
    if (this.searchButton) {
      this.http.get<UserProfileSimpleResponse[]>(this.listURL).subscribe((data) => {
        this.liste = data;
      });

      this.renderer.listen(this.searchButton.nativeElement, 'click', () => {
        if (this.searchInput) {
          this.filteredList();
        } else {
          this.searchTerm = '';
          console.error('Searchinput nicht vorhanden');
        }
      });
    }
  }

  filteredList(): void {
    if (!this.searchTerm) return;

    this.http.get<UserProfileSimpleResponse[]>(this.listURL + `/${this.searchTerm}`).subscribe((data) => {
      this.liste = data;
    });
  }

  addUserListEventListener(): void {
    if (this.listItems) {
      this.listItems.forEach((itemElement: ElementRef) => {
        const button = itemElement.nativeElement.querySelector('button');
        if (button) {
          this.renderer.listen(button, 'click', () => {
            this.onItemClick(itemElement.nativeElement.id);
          });
        }
      });
    }
  }

  onItemClick(userId: number): void {
    if (!this.user) {
      console.error('User not loaded yet');
      return;
    }

    const url = `${this.sendRequestUrl}/${this.currentUserService.getUserId()}/${userId}`; // IDs in die URL einfügen

    fetch(url, {
      method: 'POST', // Keine Body-Daten erforderlich
    })
      .then((response) => response.json()) // Immer versuchen, die Antwort als JSON zu parsen
      .then((data) => {
        if (data.error) {
          // Fehlerbehandlung, wenn eine Fehlermeldung im JSON enthalten ist
          console.error(data.error);
          alert(data.error.message);
        } else {
          // Erfolgsnachricht
          console.log(data.message);
          alert(data.message);
        }
      })
      .catch((error) => {
        console.error('Request failed:', error);
      });
  }

  onClickDelete(userId: number):void{
    if (!userId) {
      console.error('Cant get FriendId');
      return;
    }
    this.deleteFriend(userId);

}
  deleteFriend(deletedUserId: number) {
    const requestBody = {
      senderId: this.userId,
      receiverId: deletedUserId, // Korrekte Schreibweise
    };

    this.http.delete(this.deleteFriendUrl, {
      body: requestBody, // Body für DELETE-Methoden
      headers: { 'Content-Type': 'application/json' },
    }).subscribe(
      (response: any) => {
        console.log('Friend has been deleted successfully');
        alert(response?.message || 'Erfolgreich gelöscht!');
        this.listFriends(); // Aktualisiere die Freundesliste
      },
      (error) => {
        console.error('Failed to delete friend:', error);
        alert(error?.message || error?.statusText || 'Ein unbekannter Fehler ist aufgetreten');
      }
    );
  }





  listFriends() {
    this.http.get(this.myFriendListUrl + `/${this.userId}/${this.userId}`).subscribe((data) => {
      this.freundesListe = data;
    });
  }

  loadFriendListStatus(): void {
    // API-Aufruf, um den Status der Freundesliste abzurufen
    this.http.get<Boolean>(`http://localhost:8080/friends/friendlist/status/${this.userId}`).subscribe(
      (data) => {
        this.friendListStatus = Boolean(data);  // Setzt den Wert für den Status
      },
      (error) => {
        console.error('Error loading friend list status:', error);
      }
    );
  }

  // Diese Methode wird aufgerufen, wenn der Toggle geändert wird
  toggleListStatus(): void {
    const isPublic = this.friendListStatus;
    this.sendListChangeStatus(isPublic);
  }

  // Diese Methode sendet die Statusänderung der Freundesliste an das Backend
  sendListChangeStatus(isPublic: boolean): void {
    const requestBody = {
      userId: this.userId,
      friendList: isPublic,
    };

    this.http.post(this.changeListStatusUrl, requestBody).subscribe(
      (response:any) => {
        console.log('List status updated successfully');
        alert("Der Status deiner Freundesliste wurde erfolgreich geupdatet");
      },
      (error) => {
        console.error('Failed to update list status:', error);
        alert("Fehler beim Ändern des Status deiner Freundesliste");
      }
    );
  }
}
