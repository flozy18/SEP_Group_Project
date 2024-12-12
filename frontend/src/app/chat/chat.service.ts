import { Injectable } from '@angular/core';
import { Observable, Subject } from 'rxjs';
import { HttpClient } from '@angular/common/http';  // Importiere HttpClient
import { WebSocketService } from './websocket.service';// Behalte WebSocket-Service bei
import { tap} from "rxjs/operators";
import { catchError} from "rxjs/operators";
import { CurrentUserService} from "../current-user-service/current-user.service";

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

@Injectable({
  providedIn: 'root',
})
export class ChatService {
  private chats: Chat[] = [];

  private apiUrl = 'http://localhost:8080/chats'; // Deine Backend-API-URL
  private apiUrlFriends = 'http://localhost:8080/friends';

  private messageStream = new Subject<Message>();

  constructor(private http: HttpClient, private webSocketService: WebSocketService, private currentUserService: CurrentUserService) {
    this.initWebSocket();
  }

  // WebSocket initialisieren und Nachrichten empfangen
  private initWebSocket(): void {
    this.webSocketService.connect();
    this.webSocketService.messages$.subscribe((message: Message) => {
      this.handleIncomingMessage(message);
    });
  }

  private handleIncomingMessage(message: Message): void {
    const chat = this.chats.find((c) => c.id === message.chatId);
    if (chat) {
      chat.messages.push(message);
    }
    this.messageStream.next(message); // Benachrichtige Abonnenten über neue Nachrichten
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


  // Abrufen der Nachrichten für einen bestimmten Chat
  getChatMessages(chatId: string): Observable<Message[]> {
    return this.http.get<Message[]>(`${this.apiUrl}/${chatId}/messages`);  // Abrufen der Nachrichten für den Chat
  }

  // Nachricht senden
  sendMessage(chatId: string, text: string, sender: number): Observable<Message> {
    const message: Partial<Message> = {
      text,
      sender,
      chatId,
      timestamp: new Date(),
      read: false,
    };

    // Speichern der Nachricht im Backend und direkt zurückgeben
    return this.sendMessageToBackend(chatId, message as Message).pipe(
      tap((savedMessage) => {
        // Nachricht über WebSocket an alle Teilnehmer senden
        this.messageStream.next(savedMessage); // Benachrichtige Abonnenten
      }),
      catchError((error) => {
        console.error('Fehler beim Senden der Nachricht:', error);
        throw error; // Fehler weiterleiten
      })
    );
  }


  // sendMessageToBackend: Nachricht an Backend senden und speichern
  sendMessageToBackend(chatId: string, message: Message): Observable<Message> {
    return this.http.post<Message>(`${this.apiUrl}/${chatId}/messages`, message);
  }

  // Nachrichtenstrom bereitstellen
  getMessagesStream(): Observable<Message> {
    return this.messageStream.asObservable();
  }


  // Nachricht bearbeiten
  editMessage(chatId: string, messageId: string, newText: string): void {
    const chat = this.chats.find((c) => c.id === chatId);
    if (chat) {
      const message = chat.messages.find((msg) => msg.id === messageId && !msg.read);
      if (message) {
        message.text = newText;
        this.webSocketService.sendMessage({...message, edited: true}); // Änderungen über WebSocket senden
      }
    }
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

  // Nachricht als gelesen markieren
  markMessageAsRead(chatId: string, messageId: string): Observable<void> {
    const url = `${this.apiUrl}/${chatId}/messages/${messageId}/read`;
    const userId = this.currentUserService.getUserId();  // Benutzer-ID abrufen
    return this.http.put<void>(url, null, {params: {userId: userId.toString()}});  // Übergabe von userId als RequestParam
  }
}
