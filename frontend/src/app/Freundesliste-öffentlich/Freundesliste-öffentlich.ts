import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CommonModule } from '@angular/common';


@Component({
  selector: 'app-public-friend-list',
  standalone: true,
  templateUrl: 'Freundesliste-öffentlich.html',
  imports: [CommonModule],
  styleUrls: ['Freundesliste-öffentlich.css']
})
export class PublicFriendListComponent implements OnInit {

  friendList: any[] = [];
  userId: number | null = null;  // Nullable number
  friendId: number | null = null;  // Nullable number
  isPublic = false;
  isAdmin = false;

  FRIENDLIST_API_URL = 'http://localhost:8080/friends';
  USER_API_URL = 'http://localhost:8080/user';

  constructor(
      private activatedRoute: ActivatedRoute,
      private http: HttpClient
  ) { }

  ngOnInit(): void {
    this.activatedRoute.paramMap.subscribe(params => {
      const userIdParam = params.get('userId');
      const friendIdParam = params.get('friendId');

      if (userIdParam && friendIdParam) {
        this.userId = +userIdParam;
        this.friendId = +friendIdParam;
        this.isPublic = true; // Testweise Zugriff gewähren
        this.loadFriendsFriendList();
      } else {
        console.error("userId oder friendId fehlt im URL-Pfad");
      }
    });
  }


  loadFriendsFriendList(): void {
    if (this.friendId !== null) {
      this.http.get<any[]>(`${this.FRIENDLIST_API_URL}/getFriendList/${this.userId}/${this.friendId}`)
          .subscribe(response => {
            console.log("API Response:", response);
            this.friendList = response;

            // Debug-Ausgabe
            console.log("isPublic:", this.isPublic);    // Gibt den Wert von isPublic aus
            console.log("isAdmin:", this.isAdmin);      // Gibt den Wert von isAdmin aus
            console.log("friendList:", this.friendList); // Gibt die API-Daten aus
          }, error => {
            console.error("Fehler beim Laden der Freundesliste:", error);
          });
    } else {
      console.error("friendId ist null.");
    }
  }
}
