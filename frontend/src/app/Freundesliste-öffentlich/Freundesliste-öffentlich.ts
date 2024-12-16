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
    // Verwenden von paramMap, um die URL-Parameter zu extrahieren
    this.activatedRoute.paramMap.subscribe(params => {
      const userIdParam = params.get('userId');
      const friendIdParam = params.get('friendId');

      // Überprüfe, ob die Parameter vorhanden sind
      if (userIdParam && friendIdParam) {
        this.userId = +userIdParam;  // Konvertiere den Wert in eine Zahl
        this.friendId = +friendIdParam;  // Konvertiere den Wert in eine Zahl
        this.loadFriendsFriendList(); // Zugriffskontrolle durchführen
      } else {
        console.error("userId oder friendId fehlt im URL-Pfad");
      }
    });
  }


  loadFriendsFriendList(): void {
    if (this.friendId !== null) {
      this.http.get<any[]>(`${this.FRIENDLIST_API_URL}/getFriendList/${this.userId}/${this.friendId}`)
        .subscribe(response => {
          this.friendList = response;
        });
    }
  }
}

