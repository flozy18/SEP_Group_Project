import { Injectable } from '@angular/core';
import { Observable, Subject } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { WebSocketService } from './websocket.service';
import { tap} from "rxjs/operators";
import { catchError} from "rxjs/operators";
import { CurrentUserService} from "../current-user-service/current-user.service";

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

@Injectable({
  providedIn: 'root',
})
export class ChatService {
  private chats: Chat[] = [];

  private apiUrl = 'http://localhost:8080/chats';
  private apiUrlFriends = 'http://localhost:8080/friends';

  private messageStream = new Subject<Message>();

  constructor(private http: HttpClient, private webSocketService: WebSocketService, private currentUserService: CurrentUserService) {
    this.initWebSocket();
  }

  // WebSocket initialisieren und Nachrichten empfangen
  private initWebSocket(): void {
    this.webSocketService.connect();
    this.webSocketService.getMessage().subscribe((message: Message) => {
      this.handleIncomingMessage(message);
    });
  }

  private handleIncomingMessage(message: Message): void {
    const chat = this.chats.find((c) => c.id === message.chatId);
    if (chat) {
      chat.messages.push(message);
    }
    // Sende die Nachricht an den Nachrichtenstrom
    this.messageStream.next(message);
  }

  // Abrufen der Chats vom Backend
  getChats(userId: number): Observable<Chat[]> {
    return this.http.get<Chat[]>(`${this.apiUrl}?userId=${userId}`);
  }

  // Freundesliste abrufen
  getFriendList(requesterId: number, targetUserId: number): Observable<Friend[]> {
    const url = `${this.apiUrlFriends}/getFriendList/${requesterId}/${targetUserId}`;
    return this.http.get<Friend[]>(url);
  }

  // Chat-Daten direkt an das Backend senden
  createChat(chatData: { name: string; type: string; participants: number[] }): Observable<Chat> {
    return this.http.post<Chat>(this.apiUrl, chatData);
  }


  editMessage(chatId: string, messageId: string, newText: string): Observable<Message> {
    const url = `${this.apiUrl}/${chatId}/messages/${messageId}`;
    return this.http.put<Message>(url, { text: newText }); // PUT-Anfrage mit neuem Text
  }


  // Nachricht löschen
  deleteMessage(chatId: string, messageId: string): Observable<void> {
    const url = `${this.apiUrl}/${chatId}/messages/${messageId}`;
    return this.http.delete<void>(url).pipe(
        tap(() => {
          const chat = this.chats.find((c) => c.id === chatId);
          if (chat) {
            // Entfernen der Nachricht aus der lokalen Liste
            chat.messages = chat.messages.filter((msg) => msg.id !== messageId);
          }
        }),
        catchError((error) => {
          console.error('Fehler beim Löschen der Nachricht:', error);
          throw error; // Fehler weiterleiten
        })
    );
  }

  sendMessageToBackend(chatId: string, message: Partial<Message>): Observable<Message> {
    const payload = {
      text: message.text, // Nachrichtentext
      sender: message.sender // ID des Senders
    };

    return this.http.post<Message>(`${this.apiUrl}/${chatId}/messages`, payload).pipe(
      catchError((error) => {
        console.error('Fehler beim Speichern der Nachricht im Backend:', error);
        throw error; // Fehler weiterleiten
      })
    );
  }

  // Nachrichtenstrom bereitstellen
  getMessagesStream(): Observable<Message> {
    return this.messageStream.asObservable();
  }

  // Abrufen der Nachrichten für einen bestimmten Chat
  getChatMessages(chatId: string): Observable<Message[]> {
    return this.http.get<Message[]>(`${this.apiUrl}/${chatId}/messages`);  // Abrufen der Nachrichten für den Chat
  }


  // Nachricht als gelesen markieren
  markMessageAsRead(chatId: string, messageId: string): Observable<void> {
    const userId = <number>this.currentUserService.getUserId();  // Benutzer-ID abrufen
    const url = `${this.apiUrl}/${chatId}/messages/${messageId}/read`;
    return this.http.put<void>(url, null, {params: {userId: userId.toString()}});  // Übergabe von userId als RequestParam
  }

}

