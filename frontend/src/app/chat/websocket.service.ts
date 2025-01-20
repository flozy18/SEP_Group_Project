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
      const receivedMessage = JSON.parse(event.data);
      console.log('Empfangene Nachricht:', receivedMessage);

      if (!receivedMessage.action) {
        console.error('Nachricht ohne gültige Aktion empfangen:', receivedMessage);
        return; // Ignorieren, falls keine Aktion vorhanden
      }

      switch (receivedMessage.action) {
        case 'newMessage':
          console.log('Aktion empfangen: newMessage');
          this.messageSubject.next(receivedMessage);
          break;

        case 'deleteMessage':
          console.log('Nachricht gelöscht:', receivedMessage.messageId);
          this.messageSubject.next({
            type: 'delete',
            messageId: receivedMessage.messageId,
            chatId: receivedMessage.chatId,
          });
          break;

        default:
          console.error('Unbekannte Aktion empfangen:', receivedMessage.action);
          break;

        // Nachricht basierend auf Aktion verarbeiten


        //    case 'markRead':
        //      console.log('Nachricht als gelesen markiert:', receivedMessage.messageId);
        //     this.messageSubject.next({
        //        type: 'read',
        //       messageId: receivedMessage.messageId,
        //       chatId: receivedMessage.chatId,
        //       userId: receivedMessage.senderId,
        //     });
        //    break;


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
  }


  getMessage(): Observable<any> {
    return this.messageSubject.asObservable();
  }
}
