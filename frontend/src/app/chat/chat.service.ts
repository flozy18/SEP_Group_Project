import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { WebSocketSubject, webSocket } from 'rxjs/webSocket';
import { WebSocketService} from "./websocket.service";

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private apiUrl = 'http://localhost:8080';  // Backend-URL
  private socket$: WebSocketSubject<any> | undefined;

  constructor(
    private webSocketService: WebSocketService,
    private http: HttpClient
  ) {}

  // WebSocket-Verbindung aufbauen
  connectWebSocket(): void {
    this.webSocketService.connect();
  }

  // Chats abrufen
  getChats(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/chats`); // REST-API
  }

  createChat(name: string): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/chats`, { name });
  }

  // Nachrichten eines bestimmten Chats abrufen
  getMessages(chatId: string): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/chats/${chatId}/messages`); // REST-API
  }

  // Neue Nachricht senden
  sendMessage(chatId: string, text: string): void {
    const message = {
      chatId,
      text,
      timestamp: new Date().toISOString(),
    };
    this.webSocketService.sendMessage(message);
  }

  getMessagesStream(): Observable<any> {
    return this.webSocketService.messages$; // Nachrichtenstrom aus WebSocket
  }

  // Nachricht bearbeiten
  editMessage(messageId: string, text: string): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/messages/${messageId}`, { text });
  }

  // Nachricht löschen
  deleteMessage(messageId: string): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/messages/${messageId}`);
  }
}
