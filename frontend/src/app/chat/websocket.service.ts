import { Injectable } from '@angular/core';
import { webSocket, WebSocketSubject } from 'rxjs/webSocket';
import { Observable, Subject } from 'rxjs';
import { map, catchError, retry } from 'rxjs/operators';

@Injectable({
  providedIn: 'root',
})
export class WebSocketService {
  private socket$: WebSocketSubject<any> | null = null;
  private messagesSubject$ = new Subject<any>();
  public messages$ = this.messagesSubject$.asObservable();

  private WS_ENDPOINT = 'ws://localhost:8080/ws'; // WebSocket-URL

  constructor() {}

  connect(): void {
    if (!this.socket$ || this.socket$.closed) {
      this.socket$ = webSocket({
        url: this.WS_ENDPOINT,
        closeObserver: {
          next: () => {
            console.log('WebSocket Verbindung geschlossen.');
            this.socket$ = null; // Verbindung zurücksetzen
          },
        },
        openObserver: {
          next: () => {
            console.log('WebSocket Verbindung hergestellt.');
          },
        },
      });

      this.socket$.subscribe(
        (message) => {
          this.messagesSubject$.next(message); // Nachrichten weiterleiten
        },
        (err) => {
          console.error('WebSocket Fehler:', err);
          this.reconnect(); // Bei Fehlern erneut verbinden
        }
      );
    }
  }

  reconnect(): void {
    console.log('WebSocket: Wiederverbindung wird versucht...');
    setTimeout(() => this.connect(), 5000); // Nach 5 Sekunden neu verbinden
  }

  sendMessage(message: any): void {
    if (this.socket$) {
      this.socket$.next(message);
    } else {
      console.error('WebSocket ist nicht verbunden!');
    }
  }

  close(): void {
    this.socket$?.complete();
    this.socket$ = null;
  }
}
