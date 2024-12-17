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
      : `http://localhost:8080/friends/reject-request`;

    const requestData = {
      id: request.id,
      senderId: request.senderId,
      receiverId: this.userId,
    };

    console.log('Sende Anfrage an:', url);
    console.log('Request-Daten:', requestData);

    this.http.post(url, requestData).subscribe({
      next: (response) => {
        console.log('Serverantwort:', response);
        alert(`Freundschaftsanfrage wurde ${action === 'accept' ? 'angenommen' : 'abgelehnt'}.`);
        this.friendRequests = this.friendRequests.filter(req => req.id !== request.id);
      },
      error: (error) => {
        console.error('Fehlerdetails:', error);
        alert(error.message);
       // alert(`Fehler beim Bearbeiten der Anfrage: ${error.message || error.error}`);
      }
    });
  }

}
