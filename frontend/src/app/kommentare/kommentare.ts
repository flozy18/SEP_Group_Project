import { Component, OnInit } from '@angular/core';
import { KommentarService } from './kommentare.service';
import {CurrentUserService} from "../current-user-service/current-user.service";
import {ActivatedRoute} from "@angular/router";

@Component({
  selector: 'app-kommentare',
  templateUrl: './kommentare.html',
  styleUrls: ['./kommentare.css'],
})
export class KommentareComponent implements OnInit {
  activityId!: number;
  entryId!: number;
  comments: any[] = [];
  newCommentContent: string = '';

  constructor(private kommentarService: KommentarService, private currentUserService: CurrentUserService, private route: ActivatedRoute) {}

  ngOnInit(): void {
    // Extrahiere die activityId aus der URL
    this.activityId = Number(this.route.snapshot.paramMap.get('activityId'));
    this.entryId = Number(this.route.snapshot.paramMap.get('socialFeedEntryId'));
    this.loadComments();
  }

  loadComments(): void {
    if (this.activityId) {
      this.kommentarService.getCommentsByActivityId(this.activityId).subscribe(
          (data) => {
            this.comments = data;
          },
          (error) => {
            console.error('Fehler beim Laden der Kommentare:', error);
          }
      );
    } else {
      console.error('Keine gültige Activity ID gefunden.');
    }
  }


  addComment(): void {
    if (this.newCommentContent.trim()) {
      const newComment = {
        content: this.newCommentContent,
        authorName: this.currentUserService.getUserName(), // Ersetzen Sie dies durch den tatsächlichen Benutzernamen
        status: 'ACTIVE', // Standardstatus für einen neuen Kommentar
      };
      this.comments.push(newComment);

      const entryId = Number(this.route.snapshot.paramMap.get('socialFeedEntryId'));
      this.kommentarService.addCommentbySocialFeedEntry(entryId, this.newCommentContent).subscribe(() => {
        this.loadComments();
        this.newCommentContent = ''; // Clear input
      });
    }
  }

  canDeleteComment(comment: any): boolean {
    const isAuthor = comment.authorId === this.currentUserService.getUserId() ?? -1; // Default-Wert -1
    const isAdmin = this.currentUserService.isUserAdmin() ?? false; // Default-Wert false
    const isActive = comment.commentStatus === 'ACTIVE'; // Optionalprüfung

    // Sicherstellen, dass alle Werte boolean sind
    return Boolean((isAuthor || isAdmin) && isActive);
  }



  deleteComment(commentId: number): void {
    console.log('Zu löschende Kommentar-ID:', commentId); // Debugging

    if (!commentId) {
      console.error('commentId ist undefined');
      return;
    }

    this.kommentarService.removeComment(commentId).subscribe(
        () => {
          this.loadComments();
          console.log('Kommentar erfolgreich entfernt.');
        },
        (error) => {
          console.error('Fehler beim Entfernen des Kommentars:', error);
        }
    );
  }

}
