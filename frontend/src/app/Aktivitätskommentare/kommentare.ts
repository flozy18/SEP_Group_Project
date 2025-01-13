import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-comments',
  templateUrl: './kommentare.html',
  styleUrls: ['./kommentare.css']
})
export class KommentareComponent implements OnInit {
  activityId!: number; // Die Aktivitäts-ID, für die Kommentare geladen werden
  comments: any[] = []; // Liste der Kommentare
  text: string = ''; // Inhalt des neuen Kommentars
  userId!: number; // Aktueller Benutzer

  constructor(private http: HttpClient) {}

  ngOnInit() {
    this.loadComments();
  }

  // Kommentare laden
  loadComments() {
    this.http.get(`/api/comments?activityId=${this.activityId}`)
      .subscribe((data: any) => {
        this.comments = data;
      });
  }

  // Kommentar hinzufügen
  addComment() {
    if (!this.text.trim()) return;
    const newComment = {
      socialfeedId: this.activityId,
      userId: this.userId,
      content: this.text
    };

  }

  // Kommentar löschen
  deleteComment(commentId: number) {
    this.http.delete(`/api/comments/${commentId}`)
      .subscribe(() => {
        this.loadComments();
      });
  }

  // Prüfen, ob Benutzer den Kommentar löschen kann
  canDeleteComment(comment: any): boolean {
    return comment.authorId === this.userId || this.isAdmin();
  }

  // Admin-Check (mock, ersetzen mit richtiger Auth-Logik)
  isAdmin(): boolean {
    return true; // Beispiel: Rückgabe von Admin-Rechten
  }
}
