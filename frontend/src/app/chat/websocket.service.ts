import { Injectable } from '@angular/core';
import { Subject, Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class WebSocketService {
  private socket!: WebSocket;
  private messageSubject: Subject<any> = new Subject();
  private reconnectAttempts: number = 0;
  private maxReconnectAttempts: number = 10; // Maximale Anzahl von Wiederverbindungsversuchen

  constructor() {
    this.connect();
  }

  connect() {
    this.socket = new WebSocket('ws://localhost:8080/ws');

    this.socket.onmessage = (event) => {
      try {
        const receivedMessage = JSON.parse(event.data);

        // Nachricht basierend auf Aktion verarbeiten
        switch (receivedMessage.action) {
          case 'deleteMessage':
            console.log('Nachricht gelöscht:', receivedMessage.messageId);
            this.messageSubject.next({
              type: 'delete',
              messageId: receivedMessage.messageId,
              chatId: receivedMessage.chatId,
            });
            break;

          case 'markRead':
            console.log('Nachricht als gelesen markiert:', receivedMessage.messageId);
            this.messageSubject.next({
              type: 'read',
              messageId: receivedMessage.messageId,
              chatId: receivedMessage.chatId,
              userId: receivedMessage.senderId,
            });
            break;

          default:
            console.log('Unbekannte Aktion empfangen:', receivedMessage.action);
            this.messageSubject.next(receivedMessage);
        }
      } catch (error) {
        console.error('Fehler beim Verarbeiten der Nachricht:', error, event.data);
        this.messageSubject.next(event.data);
      }
    };

    this.socket.onopen = () => {
      console.log('WebSocket-Verbindung hergestellt.');
      this.reconnectAttempts = 0; // Rücksetzversuche zurücksetzen
    };

    this.socket.onclose = () => {
      console.log('WebSocket-Verbindung geschlossen.');
      this.reconnect();
    };

    this.socket.onerror = () => {
      console.error('WebSocket Fehler');
    };
  }

  reconnect() {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      console.log(`WebSocket: Wiederverbindung wird versucht... (Versuch ${this.reconnectAttempts + 1})`);
      setTimeout(() => {
        this.reconnectAttempts++;
        this.connect();
      }, 5000); // Nach 5 Sekunden neu verbinden
    } else {
      console.error('WebSocket: Maximale Wiederverbindungsversuche erreicht!');
    }
  }

  sendMessage(message: any) {
    this.socket.send(JSON.stringify(message));
    console.log('Nachricht gesendet:', message);

    // Wenn du möchtest, dass die Nachricht auch sofort in der UI angezeigt wird
  }


  getMessage(): Observable<any> {
    return this.messageSubject.asObservable();
  }
}
