import { Component, OnInit } from '@angular/core';
import { ChatService } from './chat.service';
import { CurrentUserService} from "../current-user-service/current-user.service";
import { HttpErrorResponse} from "@angular/common/http";
import { WebSocketService } from "./websocket.service";

interface Message {
  id: string;
  text: string;
  sender: number;
  chatId: string;
  timestamp: Date;
  read: boolean;
  readBy: number[]; // IDs der Benutzer, die die Nachricht gelesen haben
}

interface Chat {
  id: string;
  name: string;
  type: 'single' | 'group';
  participants: string[];
  messages: Message[];
}

interface Friend {
  id: number;
  username: string;
}


@Component({
  selector: 'app-chat',
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.scss'],
})

export class ChatComponent implements OnInit {
  currentChatId: string | null = null;
  newMessage = '';
  chats: Chat[] = []; // Typdeklaration: Liste von Chats
  messages: Message[] = []; // Typdeklaration: Liste von Nachrichten
  filteredChats: Chat[] = []; // Typdeklaration: Gefilterte Chats
  userId!: number;
  friends: Friend[] = [];
  selectedFriendId: number | null = null; // Der ausgewählte Freund
  selectedFriendIds: number[] = []; // Für Mehrfachauswahl der Freunde

  constructor(private chatService: ChatService, private currentUserService: CurrentUserService, private webSocketService: WebSocketService) {
  }

  ngOnInit(): void {
    this.userId = <number> this.currentUserService.getUserId();
    this.loadChats();
    this.loadFriendList();
    this.subscribeToMessages();
    console.log("Current User:" + this.userId);
    this.openWebSocketMessageReceiver();

  }

  openWebSocketMessageReceiver() {
    this.webSocketService.getMessages().subscribe((msg) => {
      console.log('Message received', msg.action, msg.chatId, msg.senderId)
      if(msg.chatId == this.currentChatId) {
        this.loadChats();
      }
    });
  }

  // Abonniere den Stream der Nachrichten
  subscribeToMessages(): void {
    this.chatService.getMessagesStream().subscribe(
      (message: Message) => {
        const chat = this.chats.find((c) => c.id === message.chatId);

        if (chat) {
          chat.messages.push(message);
          console.log(this.currentChatId)
          // Aktualisiere die Nachrichtenliste des aktiven Chats
          if (this.currentChatId === message.chatId) {
            this.messages.push(message);
          }
        } else {
          console.log('Neue Nachricht für unbekannten Chat:', message.chatId);
        }
      },
      (error) => {
        console.error('Fehler beim Empfangen der Nachrichten:', error);
      }
    );
  }



  loadChats(): void {
    this.chatService.getChats(this.userId).subscribe(
      (chats) => {
        this.chats = chats;
        this.filteredChats = chats;

        if (this.chats.length > 0) {
          this.selectChat(this.chats[0].id); // Erster Chat wird ausgewählt
        } else {
          console.log('Keine Chats vorhanden.'); // Fallback für leere Chat-Liste
        }
      },
      (error) => {
        console.error('Fehler beim Laden der Chats:', error);
      }
    );
  }


  loadFriendList(): void {
    const requesterId = this.userId;
    const targetUserId = requesterId; // Zielbenutzer ist der aktuelle Benutzer

    this.chatService.getFriendList(requesterId, targetUserId).subscribe(
      (friends) => {
        this.friends = friends;
      },
      (error) => {
        console.error('Fehler beim Laden der Freundesliste:', error);
      }
    );
  }

  showSingleChatPopup = false; // Modal für Einzelchat initialisiert

// Modal für Einzelchat öffnen/schließen
  toggleSingleChatPopup(): void {
    this.showSingleChatPopup = !this.showSingleChatPopup;
  }


  createChatWithFriend(): void {
    if (!this.selectedFriendId) {
      alert('Bitte wählen Sie einen Freund aus.');
      return;
    }

    const chatData = {
      name: `Chat mit ${this.selectedFriendId}`,
      type: 'single',
      participants: [this.userId, Number(this.selectedFriendId)],
    };

    this.chatService.createChat(chatData).subscribe(
      (newChat) => {
        // Chat hinzufügen und Modal schließen
        this.chats.push(newChat);
        this.filteredChats = this.chats;
        this.showSingleChatPopup = false; // Modal schließen

        console.log('Neuer Einzelchat erstellt:', chatData, this.selectedFriendId);
        this.loadChats();
      },
      (error) => {
        console.error('Fehler beim Erstellen des Einzelchats:', error);
      }
    );
  }

  showGroupChatPopup = false; // Kontrolliert das Modal
  groupChatError: string | null = null; // Fehlernachricht für Gruppenchat

// Öffnet das Modal und prüft die Freundesanzahl
  openGroupChatModal(): void {
    if (this.friends.length <= 1) {
      alert('Sie benötigen mindestens zwei Freunde, um einen Gruppenchat zu erstellen.');
      return;
    }
    this.showGroupChatPopup = true; // Modal anzeigen
  }

// Schließt das Gruppenchat-Modal
  closeGroupChatModal(): void {
    this.showGroupChatPopup = false;
    this.groupChatError = null; // Fehlernachricht zurücksetzen
  }

  // Gruppenchat erstellen
  createGroupChat(): void {
    if (this.selectedFriendIds.length < 2) {
      this.groupChatError = 'Bitte wählen Sie mindestens zwei Freunde aus.';
      return;
    }

    // Hole die Namen der ausgewählten Freunde
    const selectedFriendNames = this.friends
      .filter((friend) => this.selectedFriendIds.includes(friend.id))
      .map((friend) => friend.username);

    // Gruppenteilnehmernamen in den Chatnamen einfügen
    const chatName = `Gruppenchat mit ${selectedFriendNames.join(', ')}`;

    const participants = [this.userId, ...this.selectedFriendIds];

    const chatData = {
      name: chatName, // Dynamischer Gruppenname
      type: 'group',
      participants: participants
    };

    this.chatService.createChat(chatData).subscribe(
      (newChat) => {
        this.chats.push(newChat);
        this.filteredChats = this.chats;
        this.selectedFriendIds = []; // Zurücksetzen der Auswahl
        this.closeGroupChatModal(); // Modal schließen
        console.log('Neuer Gruppenchat erstellt:', newChat);
      },
      (error) => {
        console.error('Fehler beim Erstellen des Gruppenchats:', error);
      }
    );
  }



  filterChats(filter: 'all' | 'single' | 'group'): void {
    if (filter === 'all') {
      this.filteredChats = this.chats;
    } else {
      this.filteredChats = this.chats.filter((chat) => chat.type.toLowerCase() === filter);
    }
  }


  // Variable für den aktuellen Gesprächspartner
  currentChatPartner: string = '';

  // Methode zum Bestimmen des Chat-Partners
  setCurrentChatPartner(chat: Chat): void {
    if (chat.type === 'single' && chat.participants.length === 2) {
      // Einzelchat: Den Namen des anderen Teilnehmers anzeigen
      const friendId = chat.participants.find((p) => p !== this.userId.toString());
      const friend = this.friends.find((f) => f.id.toString() === friendId);
      this.currentChatPartner = friend ? `Chat mit ${friend.username}` : 'Unbekannter Nutzer';
    } else if (chat.type === 'group') {
      // Gruppenchat: Namen der Teilnehmer als Chatnamen
      this.currentChatPartner = chat.name;
    }
  }


  selectChat(chatId: string): void {
    this.currentChatId = chatId;
    this.chatService.getChatMessages(chatId).subscribe(
      (messages) => {
        this.messages = messages;  // Alle Nachrichten des ausgewählten Chats

        // Markiere nur empfangene Nachrichten (nicht gesendet) als gelesen
        this.messages.forEach((message) => {
          if (!message.read && message.sender !== this.userId) {
            this.markMessageAsRead(message);  // Markiere die Nachricht als gelesen
          }
        });

        const selectedChat = this.filteredChats.find(chat => chat.id === chatId);
        if (selectedChat) {
          this.setCurrentChatPartner(selectedChat);  // Bestimme den Partner für den ausgewählten Chat
        }
      },
      (error) => {
        console.error('Fehler beim Laden der Nachrichten:', error);
      }
    );
  }


  markMessageAsRead(message: Message): void {
    if (this.currentChatId && message.sender !== this.userId) {
      this.chatService.markMessageAsRead(this.currentChatId, message.id).subscribe(
        () => {
          if (!message.readBy.includes(this.userId)) {
            message.readBy.push(this.userId); // Lokal als gelesen hinzufügen
          }
        },
        (error) => {
          console.error('Fehler beim Markieren der Nachricht als gelesen:', error);
        }
      );
    }
  }

  hasChatPartnerReadMessage(message: Message): boolean {
    return message.readBy.length > 0; // Wenn mindestens ein Benutzer die Nachricht gelesen hat
  }



  sendMessage(): void {
    if (this.newMessage.trim() && this.currentChatId) {
      this.chatService.sendMessage(this.currentChatId, this.newMessage, this.userId).subscribe(
        (savedMessage) => {
          this.messages.push(savedMessage); // Nachricht zur Liste hinzufügen
          this.newMessage = ''; // Eingabefeld zurücksetzen
        },
        (error) => {
          console.error('Fehler beim Senden der Nachricht:', error);
        }
      );

      this.webSocketService.sendMessage(
        JSON.stringify({
          action: 'reloadMessages',
          senderId: this.userId.toString(),
          chatId: this.currentChatId.toString(),
        })
      );
    }
  }


  deleteMessage(messageId: string): void {
    if (this.currentChatId) {
      this.chatService.deleteMessage(this.currentChatId, messageId).subscribe(
        () => {
          // Nachricht erfolgreich gelöscht, lokal aktualisieren
          this.messages = this.messages.filter((message) => message.id !== messageId);
        },
        (error) => {
          console.error('Fehler beim Löschen der Nachricht:', error);
        }
      );
    }
  }


  editMessage(messageId: string): void {
    const message = this.messages.find(msg => msg.id === messageId);

    // Sicherheitsprüfung: Nur wenn die Nachricht existiert
    if (message) {
      const newText = prompt('Bearbeite die Nachricht:', message.text); // Standardwert ist der aktuelle Text
      if (newText && newText.trim() && this.currentChatId) {
        this.chatService.editMessage(this.currentChatId, messageId, newText).subscribe(
          (updatedMessage) => {
            message.text = updatedMessage.text; // Lokale Nachricht aktualisieren
          },
          (error) => {
            console.error('Fehler beim Bearbeiten der Nachricht:', error);
          }
        );
      }
    }
  }

  onFriendSelectionChange(friendId: number, event: Event): void {
    const checkbox = event.target as HTMLInputElement;
    if (checkbox.checked) {
      // Freund zur Liste hinzufügen
      this.selectedFriendIds.push(friendId);
    } else {
      // Freund aus der Liste entfernen
      this.selectedFriendIds = this.selectedFriendIds.filter(id => id !== friendId);
    }
  }

  getSenderName(senderId: number): string {
    const sender = this.friends.find(friend => friend.id === senderId);
    return sender ? sender.username : 'Unbekannt';
  }

}
