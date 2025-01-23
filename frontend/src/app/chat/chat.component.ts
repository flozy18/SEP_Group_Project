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
    this.userId = <number>this.currentUserService.getUserId();

    if (this.userId) {
      this.loadChats(); // Lädt die Liste der verfügbaren Chats
      this.loadFriendList(); // Lädt die Freundesliste

      // Nachrichten des aktuellen Chats laden
      if (this.currentChatId) {
        this.chatService.getChatMessages(this.currentChatId).subscribe(
          (messages) => {
            this.messages = messages;

            // Markiere empfangene Nachrichten als gelesen
            this.messages.forEach((message) => {
              if (!message.read && message.sender !== this.userId) {
                this.markMessageAsRead(message.id);
              }
            });
          },
          (error) => {
            console.error('Fehler beim Laden der Nachrichten:', error);
          }
        );
      }

      // WebSocket-Nachrichten abonnieren
      this.webSocketService.getMessage().subscribe((msg) => {
        if (msg.action === 'newMessage') {
          if (String(msg.chatId) === String(this.currentChatId)) {
            // Überprüfen, ob die Nachricht bereits existiert (z. B. durch tempMessageId oder messageId)
            const exists = this.messages.some((message) => message.id === msg.messageId || message.id === msg.tempMessageId);
            console.log(this.messages);

            if (!exists && msg.messageId !== null) { // Prüfen, ob die Nachricht eine gültige ID hat
              // Nachricht zur Liste hinzufügen, wenn sie noch nicht existiert
              const newMessage: Message = {
                id: msg.messageId,
                text: msg.text,
                sender: msg.senderId,
                chatId: msg.chatId,
                read: false,
                readBy: [],
              };

              this.messages.push(newMessage);
            }
          } else {
            console.log('Neue Nachricht in einem anderen Chat:', msg.chatId);
          }
        }
      });
    }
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

  selectChat(chatId: string): void {
    this.currentChatId = chatId;

    // WebSocket über den aktiven Chat informieren
    this.webSocketService.sendMessage(
      ({ action: 'subscribe', chatId: this.currentChatId })
    );

    // Lade Nachrichten
    this.chatService.getChatMessages(chatId).subscribe(
      (messages) => {
        this.messages = messages;
      },
      (error) => {
        console.error('Fehler beim Laden der Nachrichten:', error);
      }
    );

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


  markMessageAsRead(messageId: string): void {
    if (this.currentChatId) {
      // this.webSocketService.sendMessage({
      //   action: 'markRead',
      //   chatId: this.currentChatId,
      //    sender: this.userId,
      //    messageId: messageId,
      // });

      this.chatService.markMessageAsRead(this.currentChatId, messageId)

      // Nachricht lokal als gelesen markieren
      const message = this.messages.find(msg => msg.id === messageId);
      if (message) {
        message.read = true; // Status aktualisieren
        message.readBy.push(this.userId); // Benutzer zur Liste hinzufügen
      }

      this.webSocketService.getMessage()
    }
  }

  hasChatPartnerReadMessage(message: Message): boolean {
    return message.readBy.length > 0; // Wenn mindestens ein Benutzer die Nachricht gelesen hat
  }

  sendMessage(): void {
    if (this.newMessage.trim() && this.currentChatId) {
      // Temporäre ID für die Nachricht generieren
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
        tempMessageId: tempId, // Temporäre ID senden
        text: this.newMessage,
      };
      this.webSocketService.sendMessage(messagePayload);

      // Nachricht an das Backend senden (damit sie auch persistent gespeichert wird)
      this.chatService.sendMessageToBackend(this.currentChatId, messagePayload).subscribe(
        (savedMessage) => {
          // Synchronisiere optimistische Nachricht mit der Nachricht vom Backend
          const index = this.messages.findIndex((msg) => msg.id === tempId);
          if (index !== -1) {
            this.messages[index] = savedMessage; // Aktualisiere die optimistische Nachricht
          }
          console.log('Nachricht erfolgreich gespeichert:', savedMessage);
        },
        (error) => {
          console.error('Fehler beim Speichern der Nachricht im Backend:', error);

          // Entferne die optimistische Nachricht, falls ein Fehler auftritt
          this.messages = this.messages.filter((msg) => msg.id !== tempId);
        }
      );

      // Eingabefeld leeren
      this.newMessage = '';
    }
  }


  deleteMessage(messageId: string): void {
    if (this.currentChatId) {
      // Nachricht über WebSocket löschen
      this.webSocketService.sendMessage({
        action: 'deleteMessage',
        chatId: this.currentChatId,
        sender: this.userId,
        messageId: messageId,
      });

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
     // this.loadChats()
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

    this.loadChats()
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
