import { Injectable } from '@angular/core';
import { Subject } from "rxjs";

@Injectable({
  providedIn: 'root'
})

export class WebSocketService {
  private socket!: WebSocket;
  private messageSubject: Subject<any> = new Subject();
  private reconnectAttempts: number = 0;
  private maxReconnectAttempts: number = 10; // Maximale Anzahl von Wiederverbindungsversuchen

  constructor() {
    this.connect()
  }

  connect() {
    this.socket = new WebSocket('ws://localhost:8080/ws');
    this.socket.onmessage = (event) => {

      try {
        const data = JSON.parse(event.data);
        this.messageSubject.next(data);
        console.log("Nachricht empfangen:", data);
      }
      catch(error) {
        this.messageSubject.next(event.data);
        console.log("Nachricht empfangen:", event.data);
      }
    }

    this.socket.onopen = (event)  => {
      console.log('WebSocket-Verbindung hergestellt.');
      this.reconnectAttempts = 0; // Rücksetzversuche zurücksetzen
    }

    this.socket.onclose = (event)  => {
      console.log('WebSocket-Verbindung geschlossen.');
      this.reconnect();
    }

    this.socket.onerror = (event)  => {
      console.error('WebSocket Fehler');
    }
  }

  reconnect() {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      console.log(`WebSocket: Wiederverbindung wird versucht... (Versuch ${this.reconnectAttempts + 1})`);
      setTimeout(() => {
        console.log(`Wiederverbindungsversuch ${this.reconnectAttempts + 1}`);
        this.reconnectAttempts++;
        this.connect();
      }, 5000); // Nach 5 Sekunden neu verbinden
    } else {
      console.error('WebSocket: Maximale Wiederverbindungsversuche erreicht!');
    }
  }

  sendMessage(message: any) {
    this.socket.send(JSON.stringify(message));
    console.log("Nachricht gesendet: ", message);
  }

  getMessage() {
    return this.messageSubject.asObservable();
  }
}
