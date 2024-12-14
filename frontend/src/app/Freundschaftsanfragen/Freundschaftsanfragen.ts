import { Component, OnInit } from '@angular/core';
import { CurrentUserService } from "../current-user-service/current-user.service";
import { HttpClient } from '@angular/common/http';
import { FormsModule } from "@angular/forms";
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-friend-request',
  standalone: true,
  templateUrl: './Freundschaftsanfragen.html',
  imports: [FormsModule, CommonModule],
  styleUrls: ['./Freundschaftsanfragen.css']
})
export class FriendRequestComponent implements OnInit {
  userId: number | undefined = undefined;
  friendRequests: any[] = []; // Array von Freundschaftsanfragen
  requestListUrl: string = '';  // Die URL für die Anfragen
  requestList: any[] = []; // Array von beliebigen Objekten

  constructor(
    private currentUserService: CurrentUserService,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.userId = this.currentUserService.getUserId();
    if (this.userId) {
      // URL für den Abruf der Freundschaftsanfragen
      this.requestListUrl = `http://localhost:8080/friends/requests/${this.userId}`;
      this.fetchFriendRequests();
    }
  }

  // Funktion zum Abrufen der Freundschaftsanfragen vom Backend
  fetchFriendRequests() {
    this.http.get<any[]>(this.requestListUrl).subscribe((data) => {
      this.requestList = data;
      console.log('Empfangene Anfragen:', this.requestList); // Debugging: Ausgabe der zurückgegebenen Daten
      this.friendRequests = data; // Speichern der erhaltenen Freundschaftsanfragen
    });
  }

  // Funktion zum Verarbeiten der Anfrage (Annehmen oder Ablehnen)
  handleRequest(request: any, action: 'accept' | 'decline') {
    const url = action === 'accept'
      ? `http://localhost:8080/friends/accept-request`
      : `http://localhost:8080/friends/decline-request`;

    // Extrahieren der receiverId aus der Anfrage
    const receiverId = request.receiverId;

    const requestData = {
      id: request.id, // ID der Anfrage
      senderId: this.userId, // Der Benutzer, der die Anfrage bearbeitet
      receiverId: receiverId, // Der Empfänger der Anfrage
    };

    // Sende die Anfrage mit den Daten im Body
    this.http.post(url, requestData).subscribe(
      (response) => {
        console.log('Freundschaftsanfrage erfolgreich bearbeitet', response);

        // Entferne die Anfrage aus der Liste, wenn sie bearbeitet wurde
        this.friendRequests = this.friendRequests.filter(req => req.id !== request.id);

        // Optionale Benachrichtigung an den Benutzer:
        alert(`Die Freundschaftsanfrage wurde ${action === 'accept' ? 'angenommen' : 'abgelehnt'}.`);
      },
      (error) => {
        console.error('Fehler beim Bearbeiten der Freundschaftsanfrage:', error);
        alert('Es gab ein Problem beim Bearbeiten der Anfrage.');
      }
    );
  }
}
