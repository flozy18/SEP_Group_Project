import { Component, OnInit } from '@angular/core';

@Component({
  selector: 'app-friend-list',
  templateUrl: './friend-list.html',
  styleUrls: ['./friend-list.css']
})
export class FriendListComponent implements OnInit {
  userId: string | null = sessionStorage.getItem('userId');
  allUsers: any[] = [];
  friends: any[] = [];
  friendRequestsSent: any[] = [];
  filteredUsers: any[] = [];
  isLoading: boolean = true;

  // API-Endpunkte (Ersetze diese URLs durch die tatsächlichen Backend-URLs)
  USERS_API_URL = '/api/users';
  FRIENDS_API_URL = '/api/friends/';
  FRIEND_REQUESTS_API_URL = '/api/friend_requests/';

  ngOnInit(): void {
    if (!this.userId) {
      alert('Keine Benutzer-ID gefunden!');
      window.location.href = '/login'; // Weiterleitung zur Login-Seite, wenn keine ID vorhanden ist
    } else {
      this.loadUsers();
      this.loadFriends();
      this.loadFriendRequests();
    }
  }

  // Lade alle Nutzer aus dem Backend
  async loadUsers() {
    try {
      const response = await fetch(this.USERS_API_URL);
      this.allUsers = await response.json();
      this.filterUsers();
    } catch (error) {
      console.error('Fehler beim Laden der Nutzer:', error);
    }
  }

  // Lade die Freundesliste des aktuellen Benutzers
  async loadFriends() {
    try {
      const response = await fetch(this.FRIENDS_API_URL + this.userId);
      this.friends = await response.json();
      this.isLoading = false;
    } catch (error) {
      console.error('Fehler beim Laden der Freunde:', error);
    }
  }

  // Lade die gesendeten Freundschaftsanfragen
  async loadFriendRequests() {
    try {
      const response = await fetch(this.FRIEND_REQUESTS_API_URL + this.userId);
      this.friendRequestsSent = await response.json();
    } catch (error) {
      console.error('Fehler beim Laden der Freundschaftsanfragen:', error);
    }
  }

  // Funktion, um nach Nutzern zu filtern
  filterUsers() {
    const searchTerm = (document.getElementById('searchInput') as HTMLInputElement).value.toLowerCase();
    this.filteredUsers = this.allUsers.filter(user =>
      user.name.toLowerCase().includes(searchTerm)
    );
  }

  // Funktion, um den Statustext anzuzeigen
  getStatusText(user: any): string {
    const isFriend = this.friends.some(friend => friend.email === user.email);
    const requestSent = this.friendRequestsSent.some(request => request.email === user.email);

    if (isFriend) {
      return 'Bereits befreundet';
    } else if (requestSent) {
      return 'Freundschaftsanfrage gesendet';
    } else {
      return 'Noch keine Anfrage gesendet';
    }
  }

  // Überprüft, ob der Button deaktiviert ist
  isButtonDisabled(user: any): boolean {
    const isFriend = this.friends.some(friend => friend.email === user.email);
    const requestSent = this.friendRequestsSent.some(request => request.email === user.email);
    return isFriend || requestSent;
  }

  // Funktion, um eine Freundschaftsanfrage zu senden
  async sendFriendRequest(user: any) {
    this.friendRequestsSent.push(user);
    try {
      const response = await fetch(this.FRIEND_REQUESTS_API_URL, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({ userId: this.userId, friendId: user.id })
      });

      if (response.ok) {
        alert(`Freundschaftsanfrage an ${user.name} wurde gesendet!`);
      } else {
        alert('Fehler beim Senden der Freundschaftsanfrage.');
      }
    } catch (error) {
      console.error('Fehler beim Senden der Anfrage:', error);
      alert('Fehler beim Senden der Anfrage.');
    }
  }
}

