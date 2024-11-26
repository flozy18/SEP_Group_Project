import { Component, OnInit } from '@angular/core';
import { ChatService } from './chat.service';  // Importiere den Service für die Kommunikation mit dem Backend

@Component({
  selector: 'app-chat',
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.scss']
})
export class ChatComponent implements OnInit {
  chats: any[] = [];  // Liste der Chats
  messages: any[] = [];  // Nachrichten des aktuellen Chats
  currentChatId: string | null = null;  // Aktueller Chat, der angezeigt wird
  newMessage: string = '';  // Neue Nachricht, die der Benutzer eingibt

  constructor(private chatService: ChatService) {}

  ngOnInit(): void {
    this.loadChats();  // Chats beim Laden der Komponente laden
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

  // Methode zum Auswählen eines Chats und Laden der Nachrichten
  selectChat(chatId: string): void {
    this.currentChatId = chatId;
    this.loadMessages(chatId);  // Nachrichten des gewählten Chats laden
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
    if (this.newMessage.trim() === '') return;

    this.chatService.sendMessage(this.currentChatId!, this.newMessage).subscribe(
      (response) => {
        this.messages.push(response);  // Neue Nachricht in die Liste einfügen
        this.newMessage = '';  // Eingabefeld leeren
      },
      (error) => {
        console.error('Fehler beim Senden der Nachricht:', error);
      }
    );
  }

  // Methode zum Bearbeiten einer Nachricht
  editMessage(messageId: string, newText: string): void {
    this.chatService.editMessage(messageId, newText).subscribe(
      (updatedMessage) => {
        const index = this.messages.findIndex((msg) => msg.id === messageId);
        if (index !== -1) {
          this.messages[index] = updatedMessage;  // Nachricht aktualisieren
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
        this.messages = this.messages.filter((msg) => msg.id !== messageId);  // Nachricht aus der Liste entfernen
      },
      (error) => {
        console.error('Fehler beim Löschen der Nachricht:', error);
      }
    );
  }
}
