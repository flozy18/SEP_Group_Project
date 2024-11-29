import { Component, OnInit } from '@angular/core';
import { ChatService } from './chat.service';
import { Subscription} from "rxjs";

@Component({
  selector: 'app-chat',
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.scss']
})
export class ChatComponent implements OnInit {
  chats: any[] = []; // Liste der Chats
  messages: any[] = []; // Nachrichten des aktuellen Chats
  currentChatId: string | null = null; // Aktueller Chat, der angezeigt wird
  newMessage: string = ''; // Neue Nachricht, die der Benutzer eingibt
  newChatName: string = ''; // Name des neuen Chats
  private messageSubscription: Subscription | null = null;

  constructor(private chatService: ChatService) {}

  ngOnInit(): void {
    this.loadChats(); // Chats beim Laden der Komponente laden
    this.chatService.connectWebSocket();

    // Abonnieren des Nachrichtenstroms
    this.messageSubscription = this.chatService.getMessagesStream().subscribe(
      (message) => {
        if (message.chatId === this.currentChatId) {
          this.messages.push(message); // Nachricht zum aktuellen Chat hinzufügen
        }
      },
      (error) => {
        console.error('Fehler beim Empfang von Nachrichten:', error);
      }
    );
  }

  ngOnDestroy(): void {
    this.messageSubscription?.unsubscribe();
  }

  // Methode zum Laden der Chats
  loadChats(): void {
    this.chatService.getChats().subscribe(
      (chats) => {
        this.chats = chats;
      },
      (error) => {
        console.error('Fehler beim Laden der Chats:', error);
      }
    );
  }

  // Methode zum Erstellen eines neuen Chats
  createNewChat(): void {
    if (this.newChatName.trim() === '') return;

    this.chatService.createChat(this.newChatName).subscribe(
      (newChat) => {
        this.chats.push(newChat); // Füge den neuen Chat zur Liste hinzu
        this.newChatName = ''; // Eingabefeld leeren
        this.selectChat(newChat.id); // Wähle den neuen Chat aus
      },
      (error) => {
        console.error('Fehler beim Erstellen eines neuen Chats:', error);
      }
    );
  }

  // Methode zum Auswählen eines Chats und Laden der Nachrichten
  selectChat(chatId: string): void {
    this.currentChatId = chatId;
    this.chatService.getMessages(chatId).subscribe(
      (messages) => {
        this.messages = messages;
      },
      (error) => {
        console.error('Fehler beim Laden der Nachrichten:', error);
      }
    );
  }

  // Methode zum Laden der Nachrichten eines Chats
  loadMessages(chatId: string): void {
    this.chatService.getMessages(chatId).subscribe(
      (messages) => {
        this.messages = messages;
      },
      (error) => {
        console.error('Fehler beim Laden der Nachrichten:', error);
      }
    );
  }

  // Methode zum Senden einer neuen Nachricht
  sendMessage(): void {
    if (this.newMessage.trim() && this.currentChatId) {
      this.chatService.sendMessage(this.currentChatId, this.newMessage);
      this.newMessage = '';
    }
  }

  // Methode zum Bearbeiten einer Nachricht
  editMessage(messageId: string, newText: string): void {
    this.chatService.editMessage(messageId, newText).subscribe(
      (updatedMessage) => {
        const index = this.messages.findIndex((msg) => msg.id === messageId);
        if (index !== -1) {
          this.messages[index] = updatedMessage; // Nachricht aktualisieren
        }
      },
      (error) => {
        console.error('Fehler beim Bearbeiten der Nachricht:', error);
      }
    );
  }

  // Methode zum Löschen einer Nachricht
  deleteMessage(messageId: string): void {
    this.chatService.deleteMessage(messageId).subscribe(
      () => {
        this.messages = this.messages.filter((msg) => msg.id !== messageId); // Nachricht aus der Liste entfernen
      },
      (error) => {
        console.error('Fehler beim Löschen der Nachricht:', error);
      }
    );
  }
}
