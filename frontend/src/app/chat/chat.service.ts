import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { WebSocketSubject, webSocket } from 'rxjs/webSocket';

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private apiUrl = 'http://localhost:8080';  // Backend-URL
  private socket$: WebSocketSubject<any> | undefined;

  constructor(private http: HttpClient) {}

  // WebSocket-Verbindung aufbauen
  connect() {
    this.socket$ = webSocket('ws://localhost:8080/ws');
    this.socket$.subscribe(message => {
      console.log('WebSocket Nachricht erhalten:', message);
    });
  }

  // Chats abrufen
  getChats(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/chats`);
  }

  // Nachrichten eines bestimmten Chats abrufen
  getMessages(chatId: string): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/chats/${chatId}/messages`);
  }

  // Neue Nachricht senden
  sendMessage(chatId: string, text: string): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/chats/${chatId}/messages`, { text });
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
