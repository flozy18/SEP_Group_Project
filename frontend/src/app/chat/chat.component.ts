import { Component } from '@angular/core';
import { ChatService } from './chat.service';
import { CurrentUserService} from "../current-user-service/current-user.service";
import { HttpErrorResponse} from "@angular/common/http";

interface Message {
  id: string;
  text: string;
  sender: number;
  chatId: string;
  timestamp: Date;
  read: boolean;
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

export class ChatComponent {
  currentChatId: string | null = null;
  newMessage = '';
  chats: Chat[] = []; // Typdeklaration: Liste von Chats
  messages: Message[] = []; // Typdeklaration: Liste von Nachrichten
  filteredChats: Chat[] = []; // Typdeklaration: Gefilterte Chats
  userId = this.currentUserService.getUserId()// Typdeklaration für den Chat-Typ
  friends: Friend[] = [];
  selectedFriendId: number | null = null; // Der ausgewählte Freund
  showSingleChatOptions = false;
  showGroupChatOptions = false;
  selectedFriendIds: number[] = []; // Für Mehrfachauswahl der Freunde

  constructor(private chatService: ChatService, private currentUserService: CurrentUserService) {}

  ngOnInit(): void {
    this.loadChats();
    this.loadFriendList();
    this.subscribeToMessages();
    console.log("Current User:" + this.userId);

  }

  // Abonniere den Stream der Nachrichten
  subscribeToMessages(): void {
    this.chatService.getMessagesStream().subscribe(
      (message: Message) => {
        // Füge neue Nachricht zu den Nachrichten des aktuellen Chats hinzu
        if (this.currentChatId && message.chatId === this.currentChatId) {
          this.messages.push(message);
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

  createChatWithFriend(): void {
    if (this.selectedFriendId) {
      const chatData = {
        name: `Chat mit ${this.selectedFriendId}`,
        type: 'single',
        participants: [this.userId, Number(this.selectedFriendId)],
      };
      console.log('Daten, die an das Backend gesendet werden:', chatData);

      this.chatService.createChat(chatData).subscribe(
        (newChat) => {
          this.chats.push(newChat);
          this.filteredChats = this.chats;
          console.log('Neuer Chat erstellt:', newChat);
          this.loadChats(); // Aktualisiere die Chat-Liste
        },
        (error) => {
          console.error('Fehler beim Erstellen des Chats:', error);
        }
      );
    }
  }

  createGroupChat(): void {
    if (this.selectedFriendIds.length > 0) {
      const participants = [this.userId, ...this.selectedFriendIds];

      const chatData = {
        name: `Gruppenchat mit ${participants.length - 1} Freunden`,
        type: 'group',
        participants: participants
      };

      this.chatService.createChat(chatData).subscribe(
        (newChat) => {
          this.chats.push(newChat);
          this.filteredChats = this.chats;
          this.selectedFriendIds = []; // Zurücksetzen der Auswahl
          this.showGroupChatOptions = false; // Optionen ausblenden
          console.log('Neuer Gruppenchat erstellt:', newChat);
          this.loadChats(); // Aktualisiere die Chat-Liste
        },
        (error) => {
          console.error('Fehler beim Erstellen des Gruppenchats:', error);
        }
      );
    } else {
      alert('Bitte wählen Sie mindestens einen Freund aus.');
    }
  }

  filterChats(filter: 'all' | 'single' | 'group'): void {
    if (filter === 'all') {
      this.filteredChats = this.chats;
    } else {
      this.filteredChats = this.chats.filter((chat) => chat.type === filter);
    }
  }

  // Variable für den aktuellen Gesprächspartner
  currentChatPartner: string = '';

  // Methode zum Bestimmen des Chat-Partners
  setCurrentChatPartner(chat: Chat): void {
    if (chat.type === 'single' && chat.participants.length === 2) {
      // Bei Einzelchats, den Namen des anderen Teilnehmers anzeigen
      this.currentChatPartner = chat.participants.find(p => p !== this.userId.toString()) || 'Unbekannter Nutzer';
    } else if (chat.type === 'group') {
      // Für Gruppenchats die Teilnehmernamen anzeigen
      this.currentChatPartner = chat.participants.join(', ');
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
    if (this.currentChatId && message.sender !== this.userId) {  // Nachricht muss vom anderen Benutzer stammen
      this.chatService.markMessageAsRead(this.currentChatId, message.id).subscribe(
        () => {
          message.read = true;  // Lokal als gelesen markieren
        },
        (error: HttpErrorResponse) => {
          console.error('Fehler beim Markieren der Nachricht als gelesen:', error);
        }
      );
    }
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


  private refreshMessages(): void {
    if (this.currentChatId) {
      this.chatService.getChatMessages(this.currentChatId).subscribe((messages: Message[]) => {
        this.messages = messages; // Fülle die Nachrichten des aktuellen Chats
      });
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


  private colorPalette: string[] = [
    '#FFB3BA', // Pastellrot
    '#FFDFBA', // Pastellorange
    '#FFFFBA', // Pastellgelb
    '#BAFFC9', // Pastellgrün
    '#BAE1FF', // Pastellblau
    '#D7BAFF', // Pastellviolett
    '#FFC2E2', // Pastellrosa
    '#C2FFFF', // Pastelltürkis
    '#FFD9C2', // Pastellkoralle
    '#E6FFBA', // Pastelllimettengrün
  ];

  private userColors: Map<number, string> = new Map(); // Speichert die zugeordneten Farben

  getUserColor(senderId: number): string {
    if (!this.userColors.has(senderId)) {
      const color = this.colorPalette[this.userColors.size % this.colorPalette.length];
      this.userColors.set(senderId, color); // Weist eine Farbe zu
    }
    return this.userColors.get(senderId)!; // Gibt die Farbe zurück
  }

}
