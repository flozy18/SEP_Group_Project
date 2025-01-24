import { Component, OnInit } from '@angular/core';
import { ChatService } from './chat.service';
import { CurrentUserService} from "../current-user-service/current-user.service";
import { WebSocketService } from "./websocket.service";
import { v4 as uuidv4 } from 'uuid';


interface Message {
  id: string;
  text: string;
  sender: number;
  chatId: string;
  read: boolean;
  readBy: number[];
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
    this.userId = <number>this.currentUserService.getUserId();

    if (this.userId) {
      this.loadChats();
      this.loadFriendList();

      // Starte das Polling für neue Chats
      this.startPollingForChats();

      if (this.currentChatId) {
        this.chatService.getChatMessages(this.currentChatId).subscribe(
          (messages) => {
            this.messages = messages;
          },
          (error) => {
            console.error('Fehler beim Laden der Nachrichten:', error);
          }
        );
      }

      this.webSocketService.getMessage().subscribe((msg) => {
        if (msg.action === 'newMessage' && String(msg.chatId) === String(this.currentChatId)) {
          const existingIndex = this.messages.findIndex(
            (message) => message.id === msg.messageId || message.id === msg.tempMessageId
          );

          if (existingIndex !== -1) {
            // Aktualisiere die optimistische Nachricht
            this.messages[existingIndex] = { ...this.messages[existingIndex], ...msg };
          } else {
            // Nachricht hinzufügen, wenn sie nicht existiert
            this.messages.push(msg);
          }
        }
      });
    }
  }


  ngOnDestroy(): void {
    this.stopPolling(); // Polling stoppen, wenn die Komponente zerstört wird
  }

  private pollingInterval: any; // Variable für den Intervall


  startPolling(): void {
    this.stopPolling(); // Vorheriges Polling stoppen (falls aktiv)
    this.pollingInterval = setInterval(() => {
      this.loadMessages();
    }, 1000);
  }

  stopPolling(): void {
    if (this.pollingInterval) {
      clearInterval(this.pollingInterval);
      this.pollingInterval = null;
    }
  }

  private pollingChatsInterval: any; // Variable für den Chat-Polling-Intervall

  startPollingForChats(): void {
    this.stopPollingForChats(); // Stelle sicher, dass kein doppeltes Polling läuft
    this.pollingChatsInterval = setInterval(() => {
      this.loadChats(); // Lade alle Chats und prüfe auf neue
    }, 3000);
  }

  stopPollingForChats(): void {
    if (this.pollingChatsInterval) {
      clearInterval(this.pollingChatsInterval);
      this.pollingChatsInterval = null;
    }
  }



  loadMessages(): void {
    if (this.currentChatId) {
      this.chatService.getChatMessages(this.currentChatId).subscribe(
        (messages) => {
          this.messages = messages;

          // Nur empfangene Nachrichten als gelesen markieren
          this.messages.forEach((message) => {
            if (!message.read && message.sender !== this.userId) {
              this.markMessageAsRead(message.id);
            }
          });
        },
        (error) => console.error('Fehler beim Laden der Nachrichten:', error)
      );
    }
  }


  loadChats(): void {
    this.chatService.getChats(this.userId).subscribe(
      (chats) => {
        this.chats = chats;
        this.filteredChats = chats;

        if (this.chats.length > 0) {
          // Prüfen, ob ein aktueller Chat geöffnet ist
          if (this.currentChatId) {
            const chatExists = this.chats.some(chat => chat.id === this.currentChatId);
            if (chatExists) {
            } else {
              this.selectChat(this.chats[0].id); // Fallback: Erster Chat wird geöffnet
            }
          } else {
            this.selectChat(this.chats[0].id); // Fallback: Erster Chat wird geöffnet
          }
        } else {
          console.log('Keine Chats vorhanden.'); // Fallback für leere Chat-Liste
        }
      },
      (error) => {
        console.error('Fehler beim Laden der Chats:', error);
      }
    );
  }


  selectChat(chatId: string): void {
    this.currentChatId = chatId;

    // WebSocket über den aktiven Chat informieren
    this.webSocketService.sendMessage(
      ({ action: 'subscribe', chatId: this.currentChatId })
    );

    // Lade Nachrichten und markiere sie als gelesen
    this.chatService.getChatMessages(chatId).subscribe(
      (messages) => {
        this.messages = messages;
      },
      (error) => {
        console.error('Fehler beim Laden der Nachrichten:', error);
      }
    );
    // Starte das Polling für den neuen Chat
    this.startPolling()

  }

  // Variable für den aktuellen Gesprächspartner
  currentChatPartner: string = '';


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

        this.selectChat(newChat.id);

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


  markMessageAsRead(messageId: string): void {
    if (this.currentChatId) {
      const message = this.messages.find((msg) => msg.id === messageId);


      // Prüfen, ob die Nachricht nicht vom Benutzer gesendet wurde
      if (message && message.sender !== this.userId) {
        console.log("Sender: " + message.sender);
        console.log("User: " + this.userId);

        message.read = true; // Status lokal aktualisieren
        if (!message.readBy.includes(this.userId)) {
          message.readBy.push(this.userId); // Benutzer-ID hinzufügen
        }

        // Nachricht im Backend als gelesen markieren
        this.chatService.markMessageAsRead(this.currentChatId, messageId).subscribe(
          () => {
            console.log(`Nachricht ${messageId} erfolgreich als gelesen markiert.`);
          },
          (error) => {
            console.error(`Fehler beim Markieren der Nachricht ${messageId} als gelesen:`, error);

            // Rückgängig machen bei Fehler
            message.read = false;
            message.readBy = message.readBy.filter((id) => id !== this.userId);
          }
        );
      }
    }
  }



  hasChatPartnerReadMessage(message: Message): boolean {
    // Prüfe, ob die Nachricht von mindestens einem anderen Benutzer gelesen wurde
    return message.readBy.some((userId) => userId !== this.userId);
  }


  sendMessage(): void {
    if (this.newMessage.trim() && this.currentChatId) {
      const tempId = uuidv4();

      // Temporäre Nachricht erstellen
      const tempMessage: Message = {
        id: tempId,
        text: this.newMessage,
        sender: this.userId,
        chatId: this.currentChatId,
        read: false,
        readBy: [],
      };

      // Nachricht optimistisch zur Liste hinzufügen
      this.messages.push(tempMessage);

      // Nachricht über WebSocket senden
      const messagePayload = {
        action: 'newMessage',
        chatId: this.currentChatId,
        sender: this.userId,
        tempMessageId: tempId,
        text: this.newMessage,
      };
      this.webSocketService.sendMessage(messagePayload);

      // Nachricht an das Backend senden
      this.chatService.sendMessageToBackend(this.currentChatId, messagePayload).subscribe(
        (savedMessage) => {
          // Synchronisiere die optimistische Nachricht mit der endgültigen Nachricht
          const index = this.messages.findIndex((msg) => msg.id === tempId);
          if (index !== -1) {
            this.messages[index] = savedMessage;
          }
        },
        (error) => {
          console.error('Fehler beim Senden der Nachricht:', error);

          // Entferne die temporäre Nachricht, falls ein Fehler auftritt
          this.messages = this.messages.filter((msg) => msg.id !== tempId);
        }
      );

      this.newMessage = '';
    }
  }


  deleteMessage(messageId: string): void {
    if (this.currentChatId) {
      // Nachricht über REST-API löschen und lokal aktualisieren
      this.chatService.deleteMessage(this.currentChatId, messageId).subscribe(
        () => {
          console.log('Nachricht erfolgreich über REST gelöscht.');
        },
        (error) => {
          console.error('Fehler beim Löschen der Nachricht über REST:', error);
        }
      );

      // Nachricht lokal entfernen
      this.messages = this.messages.filter((message) => message.id !== messageId);

      this.webSocketService.getMessage()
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

  getSenderName(sender: number): string {
    if (sender === this.userId) {
      return 'Du';
    }

    const friend = this.friends.find((friend) => friend.id === sender);
    return friend ? friend.username : 'Unbekannt';
  }

}
