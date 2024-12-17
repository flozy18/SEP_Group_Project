import {Component, OnInit} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import {HttpClient} from '@angular/common/http';
import {CommonModule} from '@angular/common';


@Component({
  selector: 'app-public-friend-list',
  standalone: true,
  templateUrl: 'Freundesliste-öffentlich.html',
  imports: [CommonModule],
  styleUrls: ['Freundesliste-öffentlich.css']
})
export class PublicFriendListComponent implements OnInit {

  friendList: any[] = [];
  userId!: number;  // Nullable number
  friendId!: number;  // Nullable number
  friendName!: string;

  FRIENDLIST_API_URL = 'http://localhost:8080/friends';
  USER_API_URL = 'http://localhost:8080/user';
  accessAllowed!: boolean;

  constructor(
      private activatedRoute: ActivatedRoute,
      private http: HttpClient
  ) { }

  ngOnInit(): void {
    this.activatedRoute.paramMap.subscribe(params => {
      const userIdParam = params.get('userId');
      const friendIdParam = params.get('friendId');
      const friendNameParam = params.get('friendName');

      if (userIdParam && friendIdParam && friendNameParam) {
        this.userId = Number(userIdParam);
        this.friendId = Number(friendIdParam);
        this.friendName = friendNameParam;
        if(this.userId && this.friendId) {
          this.loadFriendsFriendList();
        }
      } else {
        console.error("userId oder friendId fehlt im URL-Pfad");
      }
    });
  }

  loadFriendsFriendList(): void {
    if (this.friendId !== null) {
      this.http.get<any[]>(`${this.FRIENDLIST_API_URL}/getFriendList/${this.userId}/${this.friendId}`)
        .subscribe(
          response => {
            // console.log("API Response:", response);
            this.friendList = response;
            this.accessAllowed = true;
            // Debug-Ausgabe
            // console.log("friendList:", this.friendList); // Gibt die API-Daten aus
          },
          error => {
            this.accessAllowed = false;
          });
    } else {
      console.error("friendId ist null.");
    }
  }
}
