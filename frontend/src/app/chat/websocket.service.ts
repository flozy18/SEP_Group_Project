import { Injectable } from '@angular/core';
import { webSocket, WebSocketSubject } from 'rxjs/webSocket';
import { filter, Subject } from 'rxjs';
import { catchError, retry, switchMap } from 'rxjs/operators';
import { Observable} from "rxjs";


@Injectable({
  providedIn: 'root',
})
export class WebSocketService {
  private socket$: WebSocketSubject<any> | null = null;
  private messagesSubject$ = new Subject<any>();
  public messages$ = this.messagesSubject$.asObservable();

  private WS_ENDPOINT = 'ws://localhost:8080/ws'; // WebSocket-URL
  private reconnectAttempts = 0;
  private maxReconnectAttempts = 5; // Maximale Anzahl der Versuche

  constructor() {}

  connect(): void {
    if (!this.socket$ || this.socket$.closed) {
      this.socket$ = webSocket({
        url: this.WS_ENDPOINT,
        closeObserver: {
          next: () => {
            console.log('WebSocket-Verbindung geschlossen.');
            this.socket$ = null; // Verbindung zurücksetzen
          },
        },
        openObserver: {
          next: () => {
            console.log('WebSocket-Verbindung hergestellt.');
            this.reconnectAttempts = 0; // Rücksetzversuche zurücksetzen
          },
        },
        deserializer: (msg) => {
          try {
            return JSON.parse(msg.data); // Nachricht als JSON parsen
          } catch (error) {
            console.error('Ungültige JSON-Nachricht empfangen:', msg.data, error);
            return null; // `null` zurückgeben bei ungültigen Daten
          }
        },
      });

      this.socket$.pipe(
        retry({ count: this.maxReconnectAttempts, delay: 2000 }), // Versuche maximal 5 Mal zu verbinden
        catchError((err) => {
          console.error('WebSocket Fehler:', err);
          return []; // Keine Verarbeitung bei Fehler
        }),
        filter((message) => message !== null)
      ).subscribe(
        (message) => {
          this.messagesSubject$.next(message); // Weiterleitung der Nachrichten
        },
        (err) => {
          console.error('WebSocket Fehler:', err);
          this.reconnect(); // Bei Fehlern erneut verbinden
        }
      );
    }
  }

  reconnect(): void {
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

  sendMessage(message: any): void {
    if (this.socket$) {
      this.socket$.next(message);
    }
  }

  getMessages(): Observable<any> {
    return this.socket$ ? this.socket$.asObservable() : new Observable();
  }

}
